package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SoundCue {
    CLICK,
    DICE_SHAKE,
    DICE_LAND,
    PAWN_HOP,
    CAPTURE,
    ARROW_SLIDE,
    SIX_ROLLED,
    HOME_ARRIVE,
    VICTORY
}

class SoundEngine {
    private val sampleRate = 24_000
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sfxEnabled = AtomicBoolean(true)
    private val musicEnabled = AtomicBoolean(true)
    private val appForeground = AtomicBoolean(true)

    private class ActiveVoice(val samples: FloatArray, var cursor: Int = 0)
    private val activeVoices = CopyOnWriteArrayList<ActiveVoice>()
    private val sampleBank: Map<SoundCue, FloatArray>

    private var mixerJob: Job? = null
    private var audioTrack: AudioTrack? = null

    init {
        sampleBank = buildSampleBank()
    }

    fun start() {
        if (mixerJob?.isActive == true) return
        mixerJob = scope.launch {
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                null
            } ?: return@launch

            audioTrack = track
            try {
                track.play()
            } catch (_: Throwable) {
                return@launch
            }

            val chunkSize = 512
            val mixBuf = FloatArray(chunkSize)
            val pcmBuf = ShortArray(chunkSize)

            // Ambient lounge chord progression (72 BPM -> 0.8333s per beat, 4 beats per chord)
            // C maj7 -> A min7 -> F maj7 -> G sus4
            val chords = arrayOf(
                floatArrayOf(130.81f, 261.63f, 329.63f, 392.00f, 493.88f),
                floatArrayOf(110.00f, 220.00f, 261.63f, 329.63f, 392.00f),
                floatArrayOf(87.31f, 174.61f, 220.00f, 261.63f, 329.63f),
                floatArrayOf(98.00f, 196.00f, 261.63f, 293.66f, 392.00f)
            )
            val melody = arrayOf(
                floatArrayOf(523.25f, 659.25f, 783.99f, 987.77f),
                floatArrayOf(440.00f, 523.25f, 659.25f, 783.99f),
                floatArrayOf(349.23f, 440.00f, 523.25f, 659.25f),
                floatArrayOf(392.00f, 523.25f, 587.33f, 783.99f)
            )
            val beatSamples = (sampleRate * 60f / 72f).toInt()
            val delayBuf = FloatArray(sampleRate / 3) // ~333ms lounge tape delay
            var delayCursor = 0
            var sampleClock = 0L
            var prevPadSample = 0f

            while (isActive) {
                if (!appForeground.get()) {
                    try {
                        Thread.sleep(60)
                    } catch (_: InterruptedException) {
                        break
                    }
                    continue
                }

                mixBuf.fill(0f)
                val playMusic = musicEnabled.get()

                // Mix ambient acoustic lounge bed
                if (playMusic) {
                    for (i in 0 until chunkSize) {
                        val tSec = sampleClock.toDouble() / sampleRate
                        val totalBeat = (sampleClock / beatSamples).toInt()
                        val chordIdx = (totalBeat / 4) % chords.size
                        val beatInBar = totalBeat % 4
                        val beatSamplePos = (sampleClock % beatSamples).toInt()
                        val barProgress = ((sampleClock % (beatSamples * 4L)).toFloat()) / (beatSamples * 4f)

                        // Soft warm pad chord with crossfade envelope
                        val chord = chords[chordIdx]
                        var pad = 0f
                        val padEnv = sin(barProgress * PI).toFloat().coerceIn(0.15f, 1f)
                        for (c in chord.indices) {
                            val detune = 1.0 + (c - 2) * 0.0012
                            pad += sin(2.0 * PI * chord[c] * detune * tSec).toFloat() * (if (c == 0) 0.30f else 0.18f)
                        }
                        // Gentle 1-pole low-pass warmth on pad
                        prevPadSample = prevPadSample * 0.92f + (pad * padEnv) * 0.08f

                        // Delicate electric piano arpeggio note on each beat
                        val noteFreq = melody[chordIdx][beatInBar]
                        val noteT = beatSamplePos.toFloat() / sampleRate
                        val epEnv = if (noteT < 0.01f) noteT / 0.01f else exp(-noteT * 2.8f)
                        val ep = (
                            sin(2.0 * PI * noteFreq * tSec).toFloat() * 0.65f +
                                sin(2.0 * PI * noteFreq * 2.0 * tSec).toFloat() * 0.22f * exp(-noteT * 6f)
                            ) * epEnv * 0.22f

                        val delayed = delayBuf[delayCursor]
                        val dry = prevPadSample * 0.26f + ep
                        delayBuf[delayCursor] = dry * 0.42f + delayed * 0.34f
                        delayCursor = (delayCursor + 1) % delayBuf.size

                        mixBuf[i] += (dry + delayed * 0.32f) * 0.42f
                        sampleClock++
                    }
                } else {
                    sampleClock += chunkSize
                }

                // Mix active physical SFX voices
                if (sfxEnabled.get() && activeVoices.isNotEmpty()) {
                    val finished = mutableListOf<ActiveVoice>()
                    for (voice in activeVoices) {
                        val rem = voice.samples.size - voice.cursor
                        if (rem <= 0) {
                            finished.add(voice)
                            continue
                        }
                        val count = minOf(chunkSize, rem)
                        for (i in 0 until count) {
                            mixBuf[i] += voice.samples[voice.cursor + i]
                        }
                        voice.cursor += count
                        if (voice.cursor >= voice.samples.size) {
                            finished.add(voice)
                        }
                    }
                    if (finished.isNotEmpty()) {
                        activeVoices.removeAll(finished.toSet())
                    }
                } else if (!sfxEnabled.get() && activeVoices.isNotEmpty()) {
                    activeVoices.clear()
                }

                for (i in 0 until chunkSize) {
                    val soft = tanh(mixBuf[i].toDouble()).toFloat()
                    pcmBuf[i] = (soft * 30000f).toInt().coerceIn(-32767, 32767).toShort()
                }

                try {
                    track.write(pcmBuf, 0, chunkSize)
                } catch (_: Throwable) {
                    break
                }
            }
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled.set(enabled)
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled.set(enabled)
    }

    fun onForegroundChanged(foreground: Boolean) {
        appForeground.set(foreground)
        try {
            if (foreground) {
                audioTrack?.play()
            } else {
                audioTrack?.pause()
            }
        } catch (_: Throwable) {
        }
    }

    fun play(cue: SoundCue) {
        if (!sfxEnabled.get() || !appForeground.get()) return
        val buf = sampleBank[cue] ?: return
        if (activeVoices.size < 12) {
            activeVoices.add(ActiveVoice(buf))
        }
    }

    fun release() {
        appForeground.set(false)
        mixerJob?.cancel()
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
        scope.cancel()
    }

    private fun buildSampleBank(): Map<SoundCue, FloatArray> {
        return mapOf(
            SoundCue.CLICK to synthClick(),
            SoundCue.DICE_SHAKE to synthDiceRattle(),
            SoundCue.DICE_LAND to synthDiceLand(),
            SoundCue.PAWN_HOP to synthWoodTap(freq = 640f, dur = 0.075f, gain = 0.55f),
            SoundCue.CAPTURE to synthCaptureThud(),
            SoundCue.ARROW_SLIDE to synthArrowWhoosh(),
            SoundCue.SIX_ROLLED to synthChime(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f), step = 0.055f),
            SoundCue.HOME_ARRIVE to synthChime(floatArrayOf(587.33f, 739.99f, 880f, 1174.66f), step = 0.065f),
            SoundCue.VICTORY to synthChime(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f, 1318.51f), step = 0.09f)
        )
    }

    private fun synthClick(): FloatArray {
        val n = (sampleRate * 0.045f).toInt()
        val out = FloatArray(n)
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 95f)
            out[i] = (sin(2f * PI.toFloat() * 1400f * t) * 0.45f +
                sin(2f * PI.toFloat() * 480f * t) * 0.35f) * env * 0.4f
        }
        return out
    }

    private fun synthWoodTap(freq: Float, dur: Float, gain: Float): FloatArray {
        val n = (sampleRate * dur).toInt()
        val out = FloatArray(n)
        val rng = Random(42)
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val bodyEnv = exp(-t * 58f)
            val clickEnv = exp(-t * 210f)
            val transient = (rng.nextFloat() * 2f - 1f) * clickEnv * 0.35f
            val tone = (
                sin(2f * PI.toFloat() * freq * t) * 0.65f +
                    sin(2f * PI.toFloat() * freq * 1.52f * t) * 0.35f +
                    sin(2f * PI.toFloat() * 185f * t) * 0.45f
                ) * bodyEnv
            out[i] = (tone + transient) * gain
        }
        return out
    }

    private fun synthDiceRattle(): FloatArray {
        val dur = 0.38f
        val n = (sampleRate * dur).toInt()
        val out = FloatArray(n)
        val impacts = listOf(0.01f to 0.35f, 0.075f to 0.50f, 0.145f to 0.42f, 0.22f to 0.60f, 0.295f to 0.48f)
        val rng = Random(1337)
        for ((startSec, amp) in impacts) {
            val startIdx = (startSec * sampleRate).toInt()
            val pitch = 1150f + rng.nextFloat() * 450f
            val tap = synthWoodTap(freq = pitch, dur = 0.055f, gain = amp * 0.72f)
            for (j in tap.indices) {
                val idx = startIdx + j
                if (idx < n) out[idx] += tap[j]
            }
        }
        return out
    }

    private fun synthDiceLand(): FloatArray {
        val dur = 0.28f
        val n = (sampleRate * dur).toInt()
        val out = FloatArray(n)
        val bounces = listOf(0.0f to 0.85f, 0.085f to 0.42f, 0.155f to 0.22f)
        for ((bIdx, pair) in bounces.withIndex()) {
            val startIdx = (pair.first * sampleRate).toInt()
            val amp = pair.second
            val tap = synthWoodTap(freq = 860f - bIdx * 110f, dur = 0.08f, gain = amp)
            for (j in tap.indices) {
                val idx = startIdx + j
                if (idx < n) out[idx] += tap[j]
            }
        }
        return out
    }

    private fun synthCaptureThud(): FloatArray {
        val n = (sampleRate * 0.24f).toInt()
        val out = FloatArray(n)
        val rng = Random(99)
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val freqSweep = 210f * (0.45f).pow(t / 0.15f)
            val env = exp(-t * 22f)
            val snap = (rng.nextFloat() * 2f - 1f) * exp(-t * 95f) * 0.35f
            out[i] = (sin(2f * PI.toFloat() * freqSweep * t) * 0.75f * env + snap) * 0.85f
        }
        return out
    }

    private fun synthArrowWhoosh(): FloatArray {
        val n = (sampleRate * 0.28f).toInt()
        val out = FloatArray(n)
        val rng = Random(77)
        for (i in 0 until n) {
            val t = i.toFloat() / sampleRate
            val env = sin((t / 0.28f) * PI.toFloat())
            val sweep = 420f + (t / 0.28f) * 760f
            val noise = (rng.nextFloat() * 2f - 1f) * 0.18f
            out[i] = (sin(2f * PI.toFloat() * sweep * t) * 0.35f + noise) * env * 0.65f
        }
        return out
    }

    private fun synthChime(freqs: FloatArray, step: Float): FloatArray {
        val noteDur = 0.34f
        val totalDur = freqs.size * step + noteDur
        val n = (sampleRate * totalDur).toInt()
        val out = FloatArray(n)
        freqs.forEachIndexed { idx, f ->
            val start = (idx * step * sampleRate).toInt()
            val noteN = (noteDur * sampleRate).toInt()
            for (j in 0 until noteN) {
                val pos = start + j
                if (pos >= n) break
                val t = j.toFloat() / sampleRate
                val env = (if (t < 0.008f) t / 0.008f else exp(-t * 8.5f))
                val sample = (sin(2f * PI.toFloat() * f * t) * 0.6f +
                    sin(2f * PI.toFloat() * f * 2f * t) * 0.22f) * env * 0.32f
                out[pos] += sample
            }
        }
        return out
    }
}
