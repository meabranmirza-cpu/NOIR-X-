package com.example.controlcenter

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "ControlCenterCtrl"

data class ControlCenterState(
    val wifiConnected: Boolean = false,
    val cellularConnected: Boolean = false,
    val bluetoothEnabled: Boolean? = null,
    val flashlightOn: Boolean = false,
    val flashlightAvailable: Boolean = false,
    val airplaneModeOn: Boolean = false,
    val autoRotateEnabled: Boolean = true,
    val screenTimeoutMs: Int = 30_000,
    val systemBatterySaverOn: Boolean = false,
    val brightnessFraction: Float = 0.5f,
    val canWriteSystemSettings: Boolean = false,
    val mediaVolume: Int = 5,
    val mediaVolumeMax: Int = 15,
    val feedbackMessage: String? = null
)

class ControlCenterController(private val context: Context) {

    private val _state = MutableStateFlow(ControlCenterState())
    val state: StateFlow<ControlCenterState> = _state.asStateFlow()

    private val cameraManager: CameraManager? by lazy {
        try {
            context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        } catch (_: Throwable) {
            null
        }
    }
    private val audioManager: AudioManager? by lazy {
        try {
            context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        } catch (_: Throwable) {
            null
        }
    }

    private var torchCameraId: String? = null
    private var torchCallbackRegistered = false
    private var initialized = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                _state.value = _state.value.copy(flashlightOn = enabled)
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == torchCameraId) {
                _state.value = _state.value.copy(flashlightOn = false)
            }
        }
    }

    fun initialize() {
        if (!initialized) {
            initialized = true
            findTorchCamera()
        }
        refresh()
    }

    private fun findTorchCamera() {
        val cm = cameraManager ?: return
        try {
            for (id in cm.cameraIdList) {
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK) {
                    torchCameraId = id
                    break
                } else if (hasFlash && torchCameraId == null) {
                    torchCameraId = id
                }
            }
            if (torchCameraId != null && !torchCallbackRegistered) {
                cm.registerTorchCallback(
                    torchCallback,
                    android.os.Handler(android.os.Looper.getMainLooper())
                )
                torchCallbackRegistered = true
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Torch lookup failed", t)
        }
    }

    fun release() {
        if (torchCallbackRegistered) {
            try {
                cameraManager?.unregisterTorchCallback(torchCallback)
            } catch (_: Throwable) {
            }
            torchCallbackRegistered = false
        }
    }

    fun refresh() {
        if (!initialized) {
            initialized = true
            findTorchCamera()
        }
        val wifi = isWifiConnected()
        val cellular = isCellularConnected()
        val bt = readBluetoothState()
        val airplane = try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) != 0
        } catch (_: Throwable) {
            false
        }
        val autoRotate = try {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) != 0
        } catch (_: Throwable) {
            true
        }
        val timeoutMs = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, 30_000)
        } catch (_: Throwable) {
            30_000
        }
        val sysPowerSave = try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isPowerSaveMode == true
        } catch (_: Throwable) {
            false
        }
        val canWrite = try {
            Settings.System.canWrite(context)
        } catch (_: Throwable) {
            false
        }
        val rawBrightness = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        } catch (_: Throwable) {
            128
        }
        val vol = try {
            audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 5
        } catch (_: Throwable) {
            5
        }
        val maxVol = try {
            audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        } catch (_: Throwable) {
            15
        }

        _state.value = _state.value.copy(
            wifiConnected = wifi,
            cellularConnected = cellular,
            bluetoothEnabled = bt,
            flashlightAvailable = torchCameraId != null,
            airplaneModeOn = airplane,
            autoRotateEnabled = autoRotate,
            screenTimeoutMs = timeoutMs,
            systemBatterySaverOn = sysPowerSave,
            brightnessFraction = (rawBrightness / 255f).coerceIn(0.04f, 1f),
            canWriteSystemSettings = canWrite,
            mediaVolume = vol,
            mediaVolumeMax = maxVol
        )
    }

    fun clearFeedback() {
        _state.value = _state.value.copy(feedbackMessage = null)
    }

    fun toggleFlashlight() {
        val cm = cameraManager
        val id = torchCameraId
        if (cm == null || id == null) {
            _state.value = _state.value.copy(feedbackMessage = "Flashlight hardware unavailable.")
            return
        }
        try {
            val next = !_state.value.flashlightOn
            cm.setTorchMode(id, next)
            _state.value = _state.value.copy(flashlightOn = next)
        } catch (e: Exception) {
            Log.e(TAG, "setTorchMode failed", e)
            _state.value = _state.value.copy(feedbackMessage = "Unable to control flashlight.")
        }
    }

    fun setMediaVolume(level: Int) {
        val am = audioManager ?: return
        try {
            val clamped = level.coerceIn(0, _state.value.mediaVolumeMax)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
            _state.value = _state.value.copy(mediaVolume = clamped)
        } catch (e: Exception) {
            Log.w(TAG, "setStreamVolume failed", e)
        }
    }

    fun setBrightnessFraction(fraction: Float) {
        if (!Settings.System.canWrite(context)) {
            _state.value = _state.value.copy(
                canWriteSystemSettings = false,
                feedbackMessage = "Grant Modify System Settings permission to adjust brightness."
            )
            return
        }
        try {
            val value = (fraction.coerceIn(0.04f, 1f) * 255).toInt().coerceIn(10, 255)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            _state.value = _state.value.copy(brightnessFraction = value / 255f)
        } catch (e: Exception) {
            Log.e(TAG, "Brightness update failed", e)
        }
    }

    fun openWriteSettingsPermission() {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openWifiPanel() {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_WIFI
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        launchSettingsIntent(action, fallback = Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() {
        launchSettingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openAirplaneSettings() {
        launchSettingsIntent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    }

    fun openBatterySaverSettings() {
        launchSettingsIntent(Settings.ACTION_BATTERY_SAVER_SETTINGS, fallback = Settings.ACTION_SETTINGS)
    }

    fun toggleAutoRotation() {
        if (!Settings.System.canWrite(context)) {
            openDisplaySettings()
            return
        }
        try {
            val next = if (_state.value.autoRotateEnabled) 0 else 1
            Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
            _state.value = _state.value.copy(autoRotateEnabled = next != 0)
        } catch (_: Throwable) {
            openDisplaySettings()
        }
    }

    fun cycleScreenTimeout() {
        if (!Settings.System.canWrite(context)) {
            openDisplaySettings()
            return
        }
        try {
            val steps = listOf(15_000, 30_000, 60_000, 120_000, 300_000)
            val cur = _state.value.screenTimeoutMs
            val next = steps.firstOrNull { it > cur } ?: steps.first()
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, next)
            _state.value = _state.value.copy(screenTimeoutMs = next)
        } catch (_: Throwable) {
            openDisplaySettings()
        }
    }

    fun openMobileDataSettings() {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Settings.ACTION_DATA_USAGE_SETTINGS
        } else {
            Settings.ACTION_WIRELESS_SETTINGS
        }
        launchSettingsIntent(action, fallback = Settings.ACTION_WIRELESS_SETTINGS)
    }

    fun openAlarmClock() {
        try {
            context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Throwable) {
            openSystemSettings()
        }
    }

    fun openCalculator() {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALCULATOR)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            _state.value = _state.value.copy(feedbackMessage = "Calculator app not found on device.")
        }
    }

    fun openCamera() {
        try {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            _state.value = _state.value.copy(feedbackMessage = "Camera app unavailable.")
        }
    }

    fun openDisplaySettings() {
        launchSettingsIntent(Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun openSoundSettings() {
        launchSettingsIntent(Settings.ACTION_SOUND_SETTINGS)
    }

    fun openSystemSettings() {
        launchSettingsIntent(Settings.ACTION_SETTINGS)
    }

    private fun launchSettingsIntent(action: String, fallback: String = Settings.ACTION_SETTINGS) {
        try {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(fallback).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
            }
        }
    }

    private fun isWifiConnected(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        } catch (_: Exception) {
            false
        }
    }

    private fun isCellularConnected(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        } catch (_: Exception) {
            false
        }
    }

    private fun readBluetoothState(): Boolean? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                return null
            }
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            bm?.adapter?.isEnabled
        } catch (_: Exception) {
            null
        }
    }
}
