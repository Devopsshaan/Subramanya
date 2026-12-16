package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.AppLanguage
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
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "SacredAudioEngine"
private const val SAMPLE_RATE = 22050

data class AudioPlaybackState(
    val activeTrackId: String? = null,
    val activeTitle: String = "",
    val isPlaying: Boolean = false,
    val droneActive: Boolean = false,
    val spatialZoneLabel: String = "Sanctum",
    val repeatEnabled: Boolean = false,
    val speed: Float = 1.0f,
    val sleepTimerMinutes: Int = 0
)

class SacredAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var droneJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var currentChantText: String = ""
    private var currentLanguage: AppLanguage = AppLanguage.ENGLISH
    @Volatile
    private var currentSpatialPan: Float = 0f // -1f left .. +1f right
    @Volatile
    private var currentSpatialGain: Float = 1f // 0.45f far .. 1.0f sanctum

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        val current = _state.value
                        if (current.repeatEnabled && current.isPlaying && currentChantText.isNotBlank()) {
                            speakInternal(currentChantText, currentLanguage, current.speed)
                        } else if (!current.droneActive) {
                            _state.value = current.copy(isPlaying = false)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(isPlaying = false)
                    }
                })
            }
        }
    }

    /**
     * Updates stereo spatialization parameters when the devotee moves between 3D temple zones.
     * pan: -1f (left) to +1f (right); distanceFactor: 0f (closest) to 1f (outer courtyard).
     */
    fun updateSpatialListener(zoneLabel: String, pan: Float = 0f, distanceFactor: Float = 0.2f) {
        currentSpatialPan = pan.coerceIn(-1f, 1f)
        currentSpatialGain = (1f - distanceFactor.coerceIn(0f, 1f) * 0.48f).coerceIn(0.45f, 1f)
        _state.value = _state.value.copy(spatialZoneLabel = zoneLabel)
    }

    /**
     * Synthesizes a resonant stereo South Indian bronze temple bell with spatial panning and
     * distance-attenuated reverberation tail.
     */
    fun playTempleBell(pan: Float = currentSpatialPan, distanceFactor: Float = 0.15f) {
        triggerHaptic(35L)
        val clampedPan = pan.coerceIn(-1f, 1f)
        val gain = (1f - distanceFactor.coerceIn(0f, 1f) * 0.45f).coerceIn(0.45f, 1f)
        val leftGain = cos(((clampedPan + 1f) * 0.25f) * PI).toFloat() * gain
        val rightGain = sin(((clampedPan + 1f) * 0.25f) * PI).toFloat() * gain

        scope.launch {
            try {
                val durationSec = 1.85
                val numFrames = (SAMPLE_RATE * durationSec).toInt()
                val stereoBuffer = ShortArray(numFrames * 2)
                val partials = doubleArrayOf(528.0, 1056.0, 1584.0, 2140.0, 2810.0, 3420.0)
                val weights = doubleArrayOf(0.48, 0.26, 0.15, 0.09, 0.05, 0.03)
                val decays = doubleArrayOf(1.65, 2.4, 3.2, 4.4, 5.8, 7.0)

                for (i in 0 until numFrames) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0
                    for (p in partials.indices) {
                        sample += weights[p] * sin(2.0 * PI * partials[p] * t) * exp(-decays[p] * t)
                    }
                    // Gentle temple mandapam stone shimmer echo
                    val echo = if (i > 2205) {
                        val tEcho = (i - 2205).toDouble() / SAMPLE_RATE
                        0.18 * sin(2.0 * PI * 528.0 * tEcho) * exp(-2.2 * tEcho)
                    } else 0.0
                    val attack = if (t < 0.008) t / 0.008 else 1.0
                    val mono = (sample + echo) * attack * 26000.0
                    stereoBuffer[i * 2] = (mono * leftGain).toInt().coerceIn(-32767, 32767).toShort()
                    stereoBuffer[i * 2 + 1] = (mono * rightGain).toInt().coerceIn(-32767, 32767).toShort()
                }
                playOneShotStereoPcm(stereoBuffer)
            } catch (e: Exception) {
                Log.w(TAG, "Spatial bell synthesis skipped: ${e.message}")
            }
        }
    }

    fun triggerHaptic(durationMs: Long = 22L) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun toggleTanpuraDrone(baseFreqHz: Double = 130.81) {
        if (_state.value.droneActive) {
            stopDrone()
        } else {
            startDrone(baseFreqHz)
        }
    }

    private fun startDrone(baseFreqHz: Double) {
        stopDrone()
        _state.value = _state.value.copy(droneActive = true)
        droneJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val chunkFrames = SAMPLE_RATE // 1 second stereo loop
                val pcm = ShortArray(chunkFrames * 2)
                val fifth = baseFreqHz * 1.5
                val octave = baseFreqHz * 2.0

                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)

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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()

                while (isActive) {
                    val pan = currentSpatialPan
                    val gain = currentSpatialGain
                    val lGain = cos(((pan + 1f) * 0.25f) * PI).toFloat() * gain
                    val rGain = sin(((pan + 1f) * 0.25f) * PI).toFloat() * gain
                    for (i in 0 until chunkFrames) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val shimmerL = 0.86 + 0.14 * sin(2.0 * PI * 0.5 * t)
                        val shimmerR = 0.86 + 0.14 * cos(2.0 * PI * 0.5 * t)
                        val core = (
                            0.44 * sin(2.0 * PI * baseFreqHz * t) +
                                0.28 * sin(2.0 * PI * fifth * t) +
                                0.18 * sin(2.0 * PI * octave * t) +
                                0.10 * sin(2.0 * PI * octave * 1.5 * t)
                            ) * 7200.0
                        pcm[i * 2] = (core * shimmerL * lGain).toInt().coerceIn(-32767, 32767).toShort()
                        pcm[i * 2 + 1] = (core * shimmerR * rGain).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    track.write(pcm, 0, pcm.size)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Spatial tanpura drone unavailable: ${e.message}")
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
                _state.value = _state.value.copy(droneActive = false)
            }
        }
    }

    private fun stopDrone() {
        droneJob?.cancel()
        droneJob = null
        _state.value = _state.value.copy(droneActive = false)
    }

    fun playRecitation(
        trackId: String,
        title: String,
        text: String,
        language: AppLanguage = AppLanguage.ENGLISH,
        withDroneHz: Double? = null
    ) {
        currentChantText = text
        currentLanguage = language
        val speed = _state.value.speed
        _state.value = _state.value.copy(
            activeTrackId = trackId,
            activeTitle = title,
            isPlaying = true
        )
        if (withDroneHz != null) {
            startDrone(withDroneHz)
        }
        speakInternal(text, language, speed)
    }

    private fun speakInternal(text: String, language: AppLanguage, speed: Float) {
        if (!ttsReady) return
        try {
            val locale = Locale.forLanguageTag(language.bcp47Tag)
            val langResult = tts?.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            tts?.setSpeechRate(speed)
            tts?.setPitch(0.95f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "murugan_recite_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w(TAG, "TTS playback skipped: ${e.message}")
        }
    }

    fun setSpeed(speed: Float) {
        _state.value = _state.value.copy(speed = speed)
        tts?.setSpeechRate(speed)
    }

    fun toggleRepeat() {
        _state.value = _state.value.copy(repeatEnabled = !_state.value.repeatEnabled)
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        _state.value = _state.value.copy(sleepTimerMinutes = minutes)
        if (minutes > 0) {
            sleepTimerJob = scope.launch {
                delay(minutes * 60_000L)
                stopAll()
                _state.value = _state.value.copy(sleepTimerMinutes = 0)
            }
        }
    }

    fun stopAll() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        stopDrone()
        _state.value = _state.value.copy(isPlaying = false)
    }

    private fun playOneShotStereoPcm(buffer: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(buffer.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(buffer, 0, buffer.size)
        track.play()
        Thread.sleep(((buffer.size / 2) * 1000L / SAMPLE_RATE) + 120L)
        track.stop()
        track.release()
    }

    fun release() {
        stopAll()
        sleepTimerJob?.cancel()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        scope.cancel()
    }
}
