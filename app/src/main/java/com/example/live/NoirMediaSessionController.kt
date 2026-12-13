package com.example.live

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.notifications.NoirNotificationListenerService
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
import kotlin.math.PI
import kotlin.math.sin

private const val TAG = "NoirMediaCtrl"

@Immutable
data class MediaLiveState(
    val hasActiveSystemSession: Boolean = false,
    val usingNoirAmbientAudio: Boolean = false,
    val title: String = "No Active Playback",
    val artist: String = "Play any music app or tap Ambient Synth",
    val packageName: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 180_000L,
    val albumArt: ImageBitmap? = null
)

/**
 * Connects directly to Android's MediaSessionManager via NoirNotificationListenerService when granted,
 * AND provides a real AudioTrack-backed NOIR Ambient Focus Synth so Music Island & Visualizer can also
 * operate immediately as a standalone built-in audio source when no external music player is active.
 */
class NoirMediaSessionController(private val context: Context) {

    private val _state = MutableStateFlow(MediaLiveState())
    val state: StateFlow<MediaLiveState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var synthJob: Job? = null

    private var activeController: MediaController? = null
    private var listenerRegistered = false

    private val listenerComponent by lazy {
        ComponentName(context, NoirNotificationListenerService::class.java)
    }

    private val mediaSessionManager: MediaSessionManager? by lazy {
        try {
            context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        } catch (_: Throwable) {
            null
        }
    }

    private val sessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindBestController(controllers)
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            syncFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            syncFromController(activeController)
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    fun start() {
        refreshSessions()
        if (!listenerRegistered) {
            try {
                mediaSessionManager?.addOnActiveSessionsChangedListener(
                    sessionsChangedListener,
                    listenerComponent,
                    Handler(Looper.getMainLooper())
                )
                listenerRegistered = true
            } catch (_: SecurityException) {
                // Notification Access not granted yet — gracefully use fallback/Ambient Synth
            } catch (t: Throwable) {
                Log.w(TAG, "addOnActiveSessionsChangedListener failed", t)
            }
        }
        startProgressTicker()
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        stopAmbientSynth()
        if (listenerRegistered) {
            try {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            } catch (_: Throwable) {
            }
            listenerRegistered = false
        }
        try {
            activeController?.unregisterCallback(controllerCallback)
        } catch (_: Throwable) {
        }
        activeController = null
    }

    fun release() {
        stop()
        scope.cancel()
    }

    fun refreshSessions() {
        try {
            val controllers = mediaSessionManager?.getActiveSessions(listenerComponent)
            bindBestController(controllers)
        } catch (_: SecurityException) {
            if (!_state.value.usingNoirAmbientAudio) {
                _state.value = _state.value.copy(hasActiveSystemSession = false)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "getActiveSessions failed", t)
        }
    }

    private fun bindBestController(controllers: List<MediaController>?) {
        val chosen = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            try {
                activeController?.unregisterCallback(controllerCallback)
            } catch (_: Throwable) {
            }
            activeController = chosen
            try {
                chosen?.registerCallback(controllerCallback, Handler(Looper.getMainLooper()))
            } catch (_: Throwable) {
            }
        }
        if (chosen != null) {
            stopAmbientSynth(keepPlayingFlag = false)
            syncFromController(chosen)
        } else if (!_state.value.usingNoirAmbientAudio) {
            _state.value = MediaLiveState()
        }
    }

    private fun syncFromController(controller: MediaController?) {
        if (controller == null) return
        try {
            val meta = controller.metadata
            val pb = controller.playbackState
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: controller.packageName
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: "Active Media Session"
            val duration = (meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L).coerceAtLeast(1000L)
            val position = (pb?.position ?: 0L).coerceIn(0L, duration)
            val isPlaying = pb?.state == PlaybackState.STATE_PLAYING || pb?.state == PlaybackState.STATE_BUFFERING
            val bmp: Bitmap? = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)

            _state.value = MediaLiveState(
                hasActiveSystemSession = true,
                usingNoirAmbientAudio = false,
                title = title,
                artist = artist,
                packageName = controller.packageName,
                isPlaying = isPlaying,
                positionMs = position,
                durationMs = duration,
                albumArt = bmp?.asImageBitmap()
            )
        } catch (t: Throwable) {
            Log.w(TAG, "syncFromController failed", t)
        }
    }

    fun togglePlayPause() {
        val ctrl = activeController
        if (ctrl != null) {
            try {
                if (_state.value.isPlaying) ctrl.transportControls.pause()
                else ctrl.transportControls.play()
                return
            } catch (t: Throwable) {
                Log.w(TAG, "transport play/pause failed", t)
            }
        }
        // Fallback to built-in NOIR Ambient Synth
        if (_state.value.usingNoirAmbientAudio && _state.value.isPlaying) {
            stopAmbientSynth(keepPlayingFlag = false)
        } else {
            startAmbientSynth()
        }
    }

    fun skipNext() {
        val ctrl = activeController
        if (ctrl != null) {
            try {
                ctrl.transportControls.skipToNext()
                return
            } catch (_: Throwable) {
            }
        }
        if (_state.value.usingNoirAmbientAudio) {
            ambientPresetIndex = (ambientPresetIndex + 1) % ambientPresets.size
            startAmbientSynth()
        }
    }

    fun skipPrevious() {
        val ctrl = activeController
        if (ctrl != null) {
            try {
                ctrl.transportControls.skipToPrevious()
                return
            } catch (_: Throwable) {
            }
        }
        if (_state.value.usingNoirAmbientAudio) {
            ambientPresetIndex = (ambientPresetIndex - 1 + ambientPresets.size) % ambientPresets.size
            startAmbientSynth()
        }
    }

    fun seekTo(positionMs: Long) {
        val ctrl = activeController
        if (ctrl != null) {
            try {
                ctrl.transportControls.seekTo(positionMs)
                _state.value = _state.value.copy(positionMs = positionMs)
                return
            } catch (_: Throwable) {
            }
        }
        _state.value = _state.value.copy(positionMs = positionMs.coerceIn(0L, _state.value.durationMs))
    }

    private data class AmbientPreset(val title: String, val freqHz: Double)
    private val ambientPresets = listOf(
        AmbientPreset("NOIR Ambient • Obsidian Drone", 130.81),
        AmbientPreset("NOIR Focus • Emerald Fifth", 196.00),
        AmbientPreset("NOIR Sleep • Deep Theta", 110.00)
    )
    private var ambientPresetIndex = 0

    fun startAmbientSynth() {
        synthJob?.cancel()
        val preset = ambientPresets[ambientPresetIndex]
        _state.value = MediaLiveState(
            hasActiveSystemSession = false,
            usingNoirAmbientAudio = true,
            title = preset.title,
            artist = "Built-in NOIR Soundscape",
            packageName = context.packageName,
            isPlaying = true,
            positionMs = 0L,
            durationMs = 180_000L,
            albumArt = null
        )
        synthJob = scope.launch(Dispatchers.IO) {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val rawMinBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (rawMinBuf <= 0) {
                    Log.w(TAG, "AudioTrack unsupported buffer size: $rawMinBuf")
                    _state.value = _state.value.copy(isPlaying = false, usingNoirAmbientAudio = false)
                    return@launch
                }
                val minBuf = rawMinBuf.coerceAtLeast(2048)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    Log.w(TAG, "AudioTrack uninitialized: ${track.state}")
                    _state.value = _state.value.copy(isPlaying = false, usingNoirAmbientAudio = false)
                    return@launch
                }

                track.play()
                val buf = ShortArray(512)
                var phase1 = 0.0
                var phase2 = 0.0
                val step1 = 2.0 * PI * preset.freqHz / sampleRate
                val step2 = 2.0 * PI * (preset.freqHz * 1.5) / sampleRate
                while (isActive) {
                    for (i in buf.indices) {
                        val s = (sin(phase1) * 0.55 + sin(phase2) * 0.25) * 3200.0
                        buf[i] = s.toInt().toShort()
                        phase1 += step1
                        phase2 += step2
                        if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                        if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                    }
                    track.write(buf, 0, buf.size)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Ambient synth error", t)
                if (_state.value.usingNoirAmbientAudio) {
                    _state.value = _state.value.copy(isPlaying = false, usingNoirAmbientAudio = false)
                }
            } finally {
                try {
                    if (track?.state == AudioTrack.STATE_INITIALIZED) {
                        track.stop()
                    }
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun stopAmbientSynth(keepPlayingFlag: Boolean = false) {
        synthJob?.cancel()
        synthJob = null
        if (!keepPlayingFlag && _state.value.usingNoirAmbientAudio) {
            _state.value = _state.value.copy(
                isPlaying = false,
                usingNoirAmbientAudio = false
            )
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val cur = _state.value
                if (cur.isPlaying) {
                    val nextPos = (cur.positionMs + 1000L).let { p ->
                        if (p >= cur.durationMs) 0L else p
                    }
                    _state.value = cur.copy(positionMs = nextPos)
                }
                delay(1000L)
            }
        }
    }
}
