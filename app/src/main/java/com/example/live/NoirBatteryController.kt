package com.example.live

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "NoirBatteryCtrl"

@Immutable
data class BatteryLiveState(
    val levelPercent: Int = 80,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val plugTypeLabel: String = "On Battery",
    val temperatureC: Float = 30.0f,
    val voltageMv: Int = 3950,
    val healthLabel: String = "Good",
    val chargeRemainingMinutes: Int? = null,
    val capacityMahEstimate: Int? = null
)

class NoirBatteryController(private val context: Context) {

    private val _state = MutableStateFlow(BatteryLiveState())
    val state: StateFlow<BatteryLiveState> = _state.asStateFlow()

    private var registered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent != null) {
                parseBatteryIntent(intent)
            }
        }
    }

    fun start() {
        if (registered) {
            refreshNow()
            return
        }
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val sticky = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(receiver, filter)
            }
            registered = true
            if (sticky != null) parseBatteryIntent(sticky)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed registering battery receiver", t)
        }
    }

    fun stop() {
        if (!registered) return
        try {
            context.unregisterReceiver(receiver)
        } catch (_: Throwable) {
        } finally {
            registered = false
        }
    }

    fun refreshNow() {
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val sticky = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(null, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(null, filter)
            }
            if (sticky != null) parseBatteryIntent(sticky)
        } catch (_: Throwable) {
        }
    }

    private fun parseBatteryIntent(intent: Intent) {
        try {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else _state.value.levelPercent

            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            val isFull = status == BatteryManager.BATTERY_STATUS_FULL || pct >= 100

            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val plugLabel = when (plugged) {
                BatteryManager.BATTERY_PLUGGED_AC -> "Fast AC"
                BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
                else -> if (isCharging) "Charging" else "On Battery"
            }

            val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300)
            val tempC = rawTemp / 10f

            val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 3950)
            val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
            val healthLabel = when (health) {
                BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
                BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
                BatteryManager.BATTERY_HEALTH_DEAD -> "Needs Service"
                BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
                BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
                else -> "Nominal"
            }

            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val chargeCounterUah = try {
                bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
            } catch (_: Throwable) {
                null
            }
            val mah = if (chargeCounterUah != null && chargeCounterUah > 0) chargeCounterUah / 1000 else null

            val remainingMin = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && isCharging) {
                try {
                    val ms = bm?.computeChargeTimeRemaining() ?: -1L
                    if (ms > 0L) (ms / 60_000L).toInt().coerceAtLeast(1) else null
                } catch (_: Throwable) {
                    null
                }
            } else {
                null
            }

            _state.value = BatteryLiveState(
                levelPercent = pct,
                isCharging = isCharging,
                isFull = isFull,
                plugTypeLabel = plugLabel,
                temperatureC = tempC,
                voltageMv = voltageMv,
                healthLabel = healthLabel,
                chargeRemainingMinutes = remainingMin,
                capacityMahEstimate = mah
            )
        } catch (t: Throwable) {
            Log.w(TAG, "parseBatteryIntent failed", t)
        }
    }
}
