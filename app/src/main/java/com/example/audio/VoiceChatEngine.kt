package com.example.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Base64
import androidx.core.content.ContextCompat
import com.example.engine.VoiceEffect
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.math.tanh
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VoiceChatEngine(context: Context) {
    private val appContext = context.applicationContext
    private val sampleRate = 8_000
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private val _activeEffect = MutableStateFlow(VoiceEffect.NATURAL)
    val activeEffect: StateFlow<VoiceEffect> = _activeEffect.asStateFlow()

    private val _isSpeakerMuted = MutableStateFlow(false)
    val isSpeakerMuted: StateFlow<Boolean> = _isSpeakerMuted.asStateFlow()

    private val muted = AtomicBoolean(true)
    private val speakerMuted = AtomicBoolean(false)
    private var recordJob: Job? = null
    private var playbackJob: Job? = null
    private val clipQueue = Channel<Pair<String, Int>>(capacity = 16)
    private val echoRing = FloatArray(1120) // ~140ms echo buffer at 8 kHz
    private var echoCursor = 0

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun setEffect(effect: VoiceEffect) {
        _activeEffect.value = effect
    }

    fun setSpeakerMuted(mute: Boolean) {
        speakerMuted.set(mute)
        _isSpeakerMuted.value = mute
    }

    @SuppressLint("MissingPermission")
    fun startMic(onEncodedChunk: (String) -> Unit): Boolean {
        if (!hasRecordPermission()) {
            _isRecording.value = false
            _micLevel.value = 0f
            return false
        }
        muted.set(false)
        if (recordJob?.isActive == true) return true

        ensurePlaybackStarted()
        recordJob = scope.launch {
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate)

            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
            } catch (_: SecurityException) {
                null
            } catch (_: Throwable) {
                null
            }

            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                try {
                    recorder?.release()
                } catch (_: Throwable) {
                }
                _isRecording.value = false
                _micLevel.value = 0f
                return@launch
            }

            try {
                recorder.startRecording()
                _isRecording.value = true

                val subFrameSamples = 1000 // 125ms for smooth RMS meter
                val subBuf = ShortArray(subFrameSamples)
                val chunkBuf = ShortArray(4000) // 500ms packet
                var chunkCursor = 0

                while (isActive && !muted.get()) {
                    val read = recorder.read(subBuf, 0, subFrameSamples)
                    if (read <= 0) continue

                    var sumSq = 0.0
                    for (i in 0 until read) {
                        val norm = subBuf[i] / 32768.0
                        sumSq += norm * norm
                    }
                    val rms = sqrt(sumSq / read).toFloat()
                    _micLevel.value = (rms * 4.5f).coerceIn(0f, 1f)

                    val copyLen = minOf(read, chunkBuf.size - chunkCursor)
                    System.arraycopy(subBuf, 0, chunkBuf, chunkCursor, copyLen)
                    chunkCursor += copyLen

                    if (chunkCursor >= chunkBuf.size) {
                        chunkCursor = 0
                        // Gate silence softly so idle background noise does not spam packets
                        var chunkSumSq = 0.0
                        for (s in chunkBuf) {
                            val norm = s / 32768.0
                            chunkSumSq += norm * norm
                        }
                        val chunkRms = sqrt(chunkSumSq / chunkBuf.size)
                        if (chunkRms > 0.0065) {
                            val processed = applyVoiceEffect(chunkBuf, _activeEffect.value)
                            val muLaw = encodeMuLaw(processed)
                            val b64 = Base64.encodeToString(muLaw, Base64.NO_WRAP)
                            onEncodedChunk(b64)
                        }
                    }
                }
            } catch (_: Throwable) {
            } finally {
                _isRecording.value = false
                _micLevel.value = 0f
                try {
                    recorder.stop()
                } catch (_: Throwable) {
                }
                try {
                    recorder.release()
                } catch (_: Throwable) {
                }
            }
        }
        return true
    }

    fun stopMic() {
        muted.set(true)
        recordJob?.cancel()
        recordJob = null
        _isRecording.value = false
        _micLevel.value = 0f
    }

    fun playRemoteClip(audioB64: String, clipSampleRate: Int = sampleRate) {
        if (audioB64.isBlank() || speakerMuted.get()) return
        ensurePlaybackStarted()
        clipQueue.trySend(audioB64 to clipSampleRate.coerceIn(8000, 16000))
    }

    private fun ensurePlaybackStarted() {
        if (playbackJob?.isActive == true) return
        playbackJob = scope.launch {
            val minOut = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minOut * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                null
            } ?: return@launch

            try {
                track.play()
                for ((b64, _) in clipQueue) {
                    if (!isActive) break
                    val bytes = try {
                        Base64.decode(b64, Base64.DEFAULT)
                    } catch (_: IllegalArgumentException) {
                        continue
                    }
                    val pcm = decodeMuLaw(bytes)
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track.pause()
                    track.flush()
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun applyVoiceEffect(input: ShortArray, effect: VoiceEffect): ShortArray {
        if (effect == VoiceEffect.NATURAL) return input
        val n = input.size
        val out = ShortArray(n)
        val ratio = effect.pitchRatio
        val echoWet = effect.echoWet

        for (i in 0 until n) {
            // Simple windowed pitch-shift resampling keeping chunk duration bounded
            val srcPos = (i * ratio) % n
            val i0 = srcPos.toInt().coerceIn(0, n - 1)
            val i1 = (i0 + 1).coerceAtMost(n - 1)
            val frac = srcPos - i0
            val pitched = (input[i0] * (1f - frac) + input[i1] * frac) / 32768f

            val delayed = echoRing[echoCursor]
            val mixed = if (echoWet > 0f) {
                pitched * (1f - echoWet * 0.45f) + delayed * echoWet
            } else {
                pitched
            }
            echoRing[echoCursor] = mixed * 0.52f
            echoCursor = (echoCursor + 1) % echoRing.size

            val limited = tanh((mixed * 1.15f).toDouble()).toFloat()
            out[i] = (limited * 32000f).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun encodeMuLaw(pcm: ShortArray): ByteArray {
        val out = ByteArray(pcm.size)
        for (i in pcm.indices) {
            out[i] = linearToMuLaw(pcm[i].toInt())
        }
        return out
    }

    private fun decodeMuLaw(muLaw: ByteArray): ShortArray {
        val out = ShortArray(muLaw.size)
        for (i in muLaw.indices) {
            out[i] = muLawToLinear(muLaw[i])
        }
        return out
    }

    private fun linearToMuLaw(sample: Int): Byte {
        val bias = 0x84
        val clip = 32635
        val sign = if (sample < 0) 0x80 else 0
        var mag = abs(sample)
        if (mag > clip) mag = clip
        mag += bias

        var exponent = 7
        var expMask = 0x4000
        while ((mag and expMask) == 0 && exponent > 0) {
            exponent--
            expMask = expMask shr 1
        }
        val mantissa = (mag shr (exponent + 3)) and 0x0F
        val encoded = (sign or (exponent shl 4) or mantissa).inv() and 0xFF
        return encoded.toByte()
    }

    private fun muLawToLinear(ulawByte: Byte): Short {
        val u = ulawByte.toInt().inv() and 0xFF
        val sign = u and 0x80
        val exponent = (u shr 4) and 0x07
        val mantissa = u and 0x0F
        var sample = ((mantissa shl 3) + 0x84) shl exponent
        sample -= 0x84
        return (if (sign != 0) -sample else sample).toShort()
    }

    fun release() {
        stopMic()
        clipQueue.close()
        playbackJob?.cancel()
        scope.cancel()
    }
}
