package com.ferro.detector.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.ferro.detector.data.AudioMode
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-asset procedural acoustic synthesizer + tactile haptic feedback engine.
 * Synthesizes crisp Geiger clicks, harmonic Theremin pitch curves, and Sonar pings
 * in a lightweight low-latency PCM loop.
 */
class FerroAcousticEngine(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile private var running = false
    @Volatile private var currentIntensity = 0f
    @Volatile private var currentAudioMode = AudioMode.MUTE
    @Volatile private var hapticsEnabled = true

    private var audioThread: Thread? = null
    private var lastHapticMs = 0L

    fun start() {
        if (running) return
        running = true
        audioThread = Thread(::runAudioLoop, "FerroAcousticLoop").apply {
            priority = Thread.MAX_PRIORITY
            isDaemon = true
            start()
        }
    }

    fun stop() {
        running = false
        audioThread?.interrupt()
        audioThread = null
    }

    fun update(intensity: Float, audioMode: AudioMode, haptics: Boolean) {
        val clamped = intensity.coerceIn(0f, 1f)
        currentIntensity = clamped
        currentAudioMode = audioMode
        hapticsEnabled = haptics
        maybeTriggerHaptic(clamped, haptics)
    }

    fun playTareClick() {
        if (!hapticsEnabled) return
        vibrateClick(strength = 180, durationMs = 18L)
    }

    fun playPinConfirm() {
        if (!hapticsEnabled) return
        vibrateClick(strength = 230, durationMs = 28L)
    }

    private fun maybeTriggerHaptic(intensity: Float, enabled: Boolean) {
        if (!enabled || intensity < 0.08f) return
        val now = System.currentTimeMillis()
        val intervalMs = (560f - (intensity * 475f)).toLong().coerceIn(70L, 560L)
        if (now - lastHapticMs >= intervalMs) {
            lastHapticMs = now
            val amp = (55 + (intensity * 195)).toInt().coerceIn(40, 255)
            val dur = (7 + (intensity * 14)).toLong().coerceIn(6L, 22L)
            vibrateClick(amp, dur)
        }
    }

    private fun vibrateClick(strength: Int, durationMs: Long) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, strength))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    private fun runAudioLoop() {
        val sampleRate = 24000
        val chunkFrames = 600 // 25ms chunks for snappy pitch & cadence response
        val bufferBytes = maxOf(
            AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ),
            chunkFrames * 2 * 2
        )

        val track = runCatching {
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        val pcm = ShortArray(chunkFrames)
        var phase = 0.0
        var clickEnv = 0.0
        var samplesUntilNextEvent = 0
        var smoothedAmp = 0.0
        var smoothedFreq = 220.0

        runCatching { track.play() }

        try {
            while (running && !Thread.currentThread().isInterrupted) {
                val intensity = currentIntensity
                val mode = currentAudioMode

                when (mode) {
                    AudioMode.MUTE -> {
                        pcm.fill(0)
                        smoothedAmp = 0.0
                        clickEnv = 0.0
                    }

                    AudioMode.THEREMIN -> {
                        val targetFreq = 185.0 + intensity * intensity * 920.0
                        val targetAmp = if (intensity < 0.04f) 0.0 else (0.04 + intensity * 0.24)
                        for (i in 0 until chunkFrames) {
                            smoothedFreq += (targetFreq - smoothedFreq) * 0.015
                            smoothedAmp += (targetAmp - smoothedAmp) * 0.012
                            phase += (2.0 * PI * smoothedFreq) / sampleRate
                            if (phase > 2.0 * PI) phase -= 2.0 * PI
                            // Subtle rich fundamental + soft second harmonic for warm analog timbre
                            val s = sin(phase) * 0.82 + sin(phase * 2.0) * 0.14 + sin(phase * 3.0) * 0.04
                            pcm[i] = (s * smoothedAmp * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                        }
                    }

                    AudioMode.GEIGER -> {
                        val active = intensity >= 0.06f
                        val intervalSamples = (sampleRate * (0.58 - intensity * 0.51)).toInt().coerceAtLeast(1350)
                        val clickFreq = 1480.0 + intensity * 1200.0
                        for (i in 0 until chunkFrames) {
                            if (active) {
                                samplesUntilNextEvent--
                                if (samplesUntilNextEvent <= 0) {
                                    clickEnv = 1.0
                                    samplesUntilNextEvent = intervalSamples
                                }
                            }
                            clickEnv *= 0.962
                            phase += (2.0 * PI * clickFreq) / sampleRate
                            if (phase > 2.0 * PI) phase -= 2.0 * PI
                            val env = clickEnv * clickEnv
                            val amp = env * (0.20 + intensity * 0.30)
                            val sample = sin(phase) * amp
                            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                        }
                    }

                    AudioMode.PULSE -> {
                        val active = intensity >= 0.05f
                        val intervalSamples = (sampleRate * (0.92 - intensity * 0.72)).toInt().coerceAtLeast(3800)
                        val pingFreq = 520.0 + intensity * 680.0
                        for (i in 0 until chunkFrames) {
                            if (active) {
                                samplesUntilNextEvent--
                                if (samplesUntilNextEvent <= 0) {
                                    clickEnv = 1.0
                                    samplesUntilNextEvent = intervalSamples
                                }
                            }
                            clickEnv *= exp(-1.0 / (sampleRate * 0.055))
                            phase += (2.0 * PI * pingFreq) / sampleRate
                            if (phase > 2.0 * PI) phase -= 2.0 * PI
                            val sample = (sin(phase) * 0.85 + sin(phase * 1.5) * 0.15) * clickEnv * (0.14 + intensity * 0.24)
                            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                        }
                    }
                }
                track.write(pcm, 0, chunkFrames)
            }
        } catch (_: Throwable) {
            // AudioTrack torn down
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }
}
