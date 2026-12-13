package com.example.performance

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.example.core.compat.ApiCompat
import com.example.core.model.AdaptiveRenderConfig
import com.example.core.model.DeviceCapabilitiesSnapshot
import com.example.core.model.EffectiveProfile
import com.example.core.model.LauncherSettings
import com.example.core.model.PerformanceMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * NOIR Adaptive Engine
 * Evaluates device hardware, memory pressure, thermal status, battery saver, and frame pacing
 * without heavy startup benchmarks, with hysteresis to avoid rapid profile oscillation.
 */
class NoirAdaptiveEngine(private val context: Context) {

    private val _capabilities = MutableStateFlow(DeviceCapabilitiesSnapshot())
    val capabilities: StateFlow<DeviceCapabilitiesSnapshot> = _capabilities.asStateFlow()

    private val _renderConfig = MutableStateFlow(AdaptiveRenderConfig())
    val renderConfig: StateFlow<AdaptiveRenderConfig> = _renderConfig.asStateFlow()

    private var memoryPressureLevel: Int = 0
    private var lastAutoProfile: EffectiveProfile? = null
    private var consecutiveSlowSamples = 0
    private var consecutiveHealthySamples = 0
    private var lastSettings: LauncherSettings = LauncherSettings()
    private var callbacksRegistered = false

    private val componentCallbacks = object : ComponentCallbacks2 {
        override fun onConfigurationChanged(newConfig: Configuration) {
            refresh(lastSettings)
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() {
            memoryPressureLevel = 2
            refresh(lastSettings)
        }

        override fun onTrimMemory(level: Int) {
            memoryPressureLevel = when {
                level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL -> 2
                level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> 1
                else -> 0
            }
            refresh(lastSettings)
        }
    }

    fun initialize() {
        if (!callbacksRegistered) {
            try {
                (context.applicationContext ?: context).registerComponentCallbacks(componentCallbacks)
                callbacksRegistered = true
            } catch (_: Throwable) {
            }
        }
        evaluateDeviceCapabilities()
    }

    fun release() {
        if (!callbacksRegistered) return
        try {
            (context.applicationContext ?: context).unregisterComponentCallbacks(componentCallbacks)
        } catch (_: Throwable) {
        } finally {
            callbacksRegistered = false
        }
    }

    fun evaluateDeviceCapabilities(avgFrameMs: Float = 16.6f): DeviceCapabilitiesSnapshot {
        val snap = try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)

            val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1024L)
            val availRamMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(128L)
            val memoryClass = am?.memoryClass ?: 256
            val isLowRam = am?.isLowRamDevice == true || memInfo.lowMemory
            val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
            val dm = context.resources.displayMetrics
            val (_, thermalLabel) = ApiCompat.getThermalStatusLabel(context)
            val sysPowerSave = ApiCompat.isSystemPowerSave(context)

            DeviceCapabilitiesSnapshot(
                apiLevel = Build.VERSION.SDK_INT,
                totalRamMb = totalRamMb,
                availableRamMb = availRamMb,
                memoryClassMb = memoryClass,
                isLowRamDevice = isLowRam,
                cpuCores = cores,
                screenWidthPx = dm.widthPixels,
                screenHeightPx = dm.heightPixels,
                densityDpi = dm.densityDpi,
                thermalStatusLabel = thermalLabel,
                isSystemPowerSave = sysPowerSave,
                avgFrameTimeMs = avgFrameMs
            )
        } catch (_: Throwable) {
            DeviceCapabilitiesSnapshot(
                apiLevel = Build.VERSION.SDK_INT,
                avgFrameTimeMs = avgFrameMs
            )
        }
        _capabilities.value = snap
        return snap
    }

    fun reportFrameDurationMs(frameTimeMs: Float) {
        if (!lastSettings.dynamicAdaptationEnabled || lastSettings.performanceMode != PerformanceMode.AUTO) {
            return
        }
        // Hysteresis: require sustained frame drops or sustained recovery before adapting
        if (frameTimeMs > 28f) {
            consecutiveSlowSamples++
            consecutiveHealthySamples = 0
            if (consecutiveSlowSamples >= 4) {
                consecutiveSlowSamples = 0
                refresh(lastSettings, frameTimeMs)
            }
        } else {
            consecutiveHealthySamples++
            if (consecutiveHealthySamples >= 8) {
                consecutiveSlowSamples = 0
                consecutiveHealthySamples = 0
                refresh(lastSettings, frameTimeMs)
            }
        }
    }

    fun refresh(settings: LauncherSettings, latestFrameMs: Float = _capabilities.value.avgFrameTimeMs) {
        try {
            lastSettings = settings
            val snap = evaluateDeviceCapabilities(latestFrameMs)
        val (thermalSeverity, _) = ApiCompat.getThermalStatusLabel(context)
        val batterySaver = settings.batterySaverEnabled || snap.isSystemPowerSave

        val hardwareTier = computeBaselineHardwareProfile(snap)

        val resolvedProfile = when (settings.performanceMode) {
            PerformanceMode.LOW -> EffectiveProfile.LOW
            PerformanceMode.MEDIUM -> EffectiveProfile.MEDIUM
            PerformanceMode.HIGH -> EffectiveProfile.HIGH
            PerformanceMode.AUTO -> {
                var target = hardwareTier
                if (batterySaver || memoryPressureLevel >= 2 || thermalSeverity >= 3 || snap.isLowRamDevice) {
                    target = EffectiveProfile.LOW
                } else if (settings.dynamicAdaptationEnabled &&
                    (memoryPressureLevel == 1 || thermalSeverity == 2 || snap.avgFrameTimeMs > 28f)
                ) {
                    target = when (target) {
                        EffectiveProfile.HIGH -> EffectiveProfile.MEDIUM
                        EffectiveProfile.MEDIUM -> EffectiveProfile.LOW
                        EffectiveProfile.LOW -> EffectiveProfile.LOW
                    }
                }
                // Hysteresis guard for AUTO upward jumps
                val prev = lastAutoProfile
                val finalAuto = if (prev != null && target.ordinal > prev.ordinal && snap.avgFrameTimeMs > 20f) {
                    prev
                } else {
                    target
                }
                lastAutoProfile = finalAuto
                finalAuto
            }
        }

        val effectiveAfterBattery = if (batterySaver && settings.performanceMode == PerformanceMode.AUTO) {
            EffectiveProfile.LOW
        } else {
            resolvedProfile
        }

        val reason = buildString {
            append(settings.performanceMode.name)
            if (batterySaver) append(" • Battery Saver")
            if (thermalSeverity >= 2) append(" • Thermal: ${snap.thermalStatusLabel}")
            if (memoryPressureLevel >= 1) append(" • Memory Guard")
        }

        val config = when (effectiveAfterBattery) {
            EffectiveProfile.LOW -> AdaptiveRenderConfig(
                effectiveProfile = EffectiveProfile.LOW,
                blurRadiusDp = 0f,
                surfaceAlpha = if (batterySaver) 0.88f else 0.84f,
                reflectionStrength = 0.18f,
                shadowElevationDp = 3f,
                enableRenderEffectBlur = false,
                enable3DTilt = false,
                animationScale = if (settings.disableAnimations) 0f else if (settings.reducedMotion || batterySaver) 0.45f else 0.65f,
                isBatterySaverActive = batterySaver,
                adaptationReason = reason
            )
            EffectiveProfile.MEDIUM -> AdaptiveRenderConfig(
                effectiveProfile = EffectiveProfile.MEDIUM,
                blurRadiusDp = if (batterySaver) 6f else 14f,
                surfaceAlpha = 0.74f,
                reflectionStrength = if (batterySaver) 0.30f else 0.62f,
                shadowElevationDp = if (batterySaver) 4f else 9f,
                enableRenderEffectBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !batterySaver,
                enable3DTilt = !settings.reducedMotion && !batterySaver,
                animationScale = if (settings.disableAnimations) 0f else if (settings.reducedMotion) 0.5f else 0.9f,
                isBatterySaverActive = batterySaver,
                adaptationReason = reason
            )
            EffectiveProfile.HIGH -> AdaptiveRenderConfig(
                effectiveProfile = EffectiveProfile.HIGH,
                blurRadiusDp = if (batterySaver) 10f else 22f,
                surfaceAlpha = 0.66f,
                reflectionStrength = if (batterySaver) 0.45f else 1.0f,
                shadowElevationDp = if (batterySaver) 6f else 14f,
                enableRenderEffectBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !batterySaver,
                enable3DTilt = !settings.reducedMotion && !batterySaver,
                animationScale = if (settings.disableAnimations) 0f else if (settings.reducedMotion) 0.6f else 1.0f,
                isBatterySaverActive = batterySaver,
                adaptationReason = reason
            )
        }
        _renderConfig.value = config
        } catch (_: Throwable) {
        }
    }

    private fun computeBaselineHardwareProfile(snap: DeviceCapabilitiesSnapshot): EffectiveProfile {
        var score = 0
        if (snap.totalRamMb >= 7000L) score += 3
        else if (snap.totalRamMb >= 5000L) score += 2
        else if (snap.totalRamMb >= 3500L) score += 1

        if (snap.cpuCores >= 8) score += 2
        else if (snap.cpuCores >= 6) score += 1

        if (snap.apiLevel >= Build.VERSION_CODES.S) score += 1
        if (snap.isLowRamDevice || snap.availableRamMb < 900L) score -= 2

        return when {
            score >= 5 -> EffectiveProfile.HIGH
            score >= 2 -> EffectiveProfile.MEDIUM
            else -> EffectiveProfile.LOW
        }
    }
}
