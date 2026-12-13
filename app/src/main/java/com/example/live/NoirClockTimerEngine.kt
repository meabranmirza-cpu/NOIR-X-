package com.example.live

import android.app.AlarmManager
import android.content.Context
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "NoirClockTimer"

@Immutable
data class LiveActivityState(
    val timerTotalSec: Int = 300,
    val timerRemainingSec: Int = 300,
    val timerRunning: Boolean = false,
    val timerFinished: Boolean = false,
    val stopwatchElapsedMs: Long = 0L,
    val stopwatchRunning: Boolean = false,
    val stopwatchLaps: List<Long> = emptyList(),
    val nextAlarmLabel: String? = null,
    val connectivityStatusLabel: String = "Active"
)

class NoirClockTimerEngine(private val context: Context? = null) {

    private val _state = MutableStateFlow(LiveActivityState())
    val state: StateFlow<LiveActivityState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    private var lastTickMs = 0L

    fun refreshNextAlarm() {
        val ctx = context ?: return
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val next = am.nextAlarmClock
            val label = if (next != null && next.triggerTime > 0L) {
                SimpleDateFormat("EEE hh:mm a", Locale.getDefault()).format(Date(next.triggerTime))
            } else {
                null
            }
            _state.value = _state.value.copy(nextAlarmLabel = label)
        } catch (t: Throwable) {
            Log.w(TAG, "refreshNextAlarm failed", t)
        }
    }

    fun setTimerDurationSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(10, 86400)
        _state.value = _state.value.copy(
            timerTotalSec = clamped,
            timerRemainingSec = clamped,
            timerRunning = false,
            timerFinished = false
        )
    }

    fun toggleTimer() {
        val cur = _state.value
        val nextRunning = !cur.timerRunning
        val resetRemaining = if (cur.timerRemainingSec <= 0) cur.timerTotalSec else cur.timerRemainingSec
        _state.value = cur.copy(
            timerRunning = nextRunning,
            timerRemainingSec = resetRemaining,
            timerFinished = false
        )
        ensureTickerRunning()
    }

    fun resetTimer() {
        val cur = _state.value
        _state.value = cur.copy(
            timerRunning = false,
            timerRemainingSec = cur.timerTotalSec,
            timerFinished = false
        )
    }

    fun toggleStopwatch() {
        val cur = _state.value
        _state.value = cur.copy(stopwatchRunning = !cur.stopwatchRunning)
        ensureTickerRunning()
    }

    fun lapStopwatch() {
        val cur = _state.value
        if (cur.stopwatchElapsedMs <= 0L) return
        _state.value = cur.copy(stopwatchLaps = listOf(cur.stopwatchElapsedMs) + cur.stopwatchLaps.take(9))
    }

    fun resetStopwatch() {
        _state.value = _state.value.copy(
            stopwatchRunning = false,
            stopwatchElapsedMs = 0L,
            stopwatchLaps = emptyList()
        )
    }

    fun stepTick(deltaMs: Long) {
        if (deltaMs <= 0L) return
        val cur = _state.value
        var updated = cur
        if (cur.stopwatchRunning) {
            updated = updated.copy(stopwatchElapsedMs = cur.stopwatchElapsedMs + deltaMs)
        }
        if (cur.timerRunning) {
            val secStep = (deltaMs / 1000L).toInt().coerceAtLeast(1)
            val nextRem = (cur.timerRemainingSec - secStep).coerceAtLeast(0)
            updated = updated.copy(
                timerRemainingSec = nextRem,
                timerRunning = nextRem > 0,
                timerFinished = nextRem == 0
            )
        }
        _state.value = updated
    }

    private fun ensureTickerRunning() {
        if (tickJob?.isActive == true) return
        lastTickMs = System.currentTimeMillis()
        var subSecondAccumulator = 0L
        tickJob = scope.launch {
            while (isActive) {
                val cur = _state.value
                if (!cur.timerRunning && !cur.stopwatchRunning) {
                    delay(300L)
                    lastTickMs = System.currentTimeMillis()
                    continue
                }
                delay(200L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTickMs).coerceIn(50L, 2000L)
                lastTickMs = now
                var nextState = _state.value
                if (nextState.stopwatchRunning) {
                    nextState = nextState.copy(stopwatchElapsedMs = nextState.stopwatchElapsedMs + delta)
                }
                if (nextState.timerRunning) {
                    subSecondAccumulator += delta
                    if (subSecondAccumulator >= 1000L) {
                        val secs = (subSecondAccumulator / 1000L).toInt()
                        subSecondAccumulator %= 1000L
                        val rem = (nextState.timerRemainingSec - secs).coerceAtLeast(0)
                        nextState = nextState.copy(
                            timerRemainingSec = rem,
                            timerRunning = rem > 0,
                            timerFinished = rem == 0
                        )
                    }
                } else {
                    subSecondAccumulator = 0L
                }
                _state.value = nextState
            }
        }
    }

    fun release() {
        tickJob?.cancel()
        scope.cancel()
    }

    companion object {
        fun formatSeconds(totalSeconds: Int): String {
            val mins = totalSeconds / 60
            val secs = totalSeconds % 60
            return String.format(Locale.US, "%02d:%02d", mins, secs)
        }

        fun formatStopwatch(ms: Long): String {
            val totalSecs = (ms / 1000L).toInt()
            val mins = totalSecs / 60
            val secs = totalSecs % 60
            val tenths = ((ms % 1000L) / 100L).toInt()
            return String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths)
        }
    }
}
