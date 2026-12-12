package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight PCM waveform synthesizer for futuristic UI clicks, selection beeps,
 * error buzzes, terminal ticks, reward chimes, and triumphant completion fanfare.
 */
class CyberSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    private var lastTickTimeMs: Long = 0L

    fun playClick() {
        if (!isEnabled) return
        playSweep(startHz = 920.0, endHz = 1480.0, durationMs = 26, volume = 0.22f)
    }

    fun playSelect() {
        if (!isEnabled) return
        scope.launch {
            playToneSync(freqHz = 740.0, durationMs = 35, volume = 0.22f)
            playToneSync(freqHz = 1180.0, durationMs = 55, volume = 0.25f)
        }
    }

    fun playDeselect() {
        if (!isEnabled) return
        playSweep(startHz = 900.0, endHz = 480.0, durationMs = 45, volume = 0.18f)
    }

    fun playError() {
        if (!isEnabled) return
        scope.launch {
            playToneSync(freqHz = 230.0, durationMs = 70, volume = 0.28f)
            playToneSync(freqHz = 165.0, durationMs = 110, volume = 0.28f)
        }
    }

    fun playTick() {
        if (!isEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastTickTimeMs < 40L) return
        lastTickTimeMs = now
        playSweep(startHz = 1750.0, endHz = 1950.0, durationMs = 14, volume = 0.12f)
    }

    fun playReward() {
        if (!isEnabled) return
        scope.launch {
            playToneSync(freqHz = 659.25, durationMs = 65, volume = 0.24f)
            playToneSync(freqHz = 880.0, durationMs = 65, volume = 0.26f)
            playToneSync(freqHz = 1318.5, durationMs = 130, volume = 0.28f)
        }
    }

    fun playTriumph() {
        if (!isEnabled) return
        scope.launch {
            val notes = listOf(523.25 to 80, 659.25 to 80, 783.99 to 80, 1046.50 to 240)
            notes.forEach { (freq, dur) ->
                playToneSync(freqHz = freq, durationMs = dur, volume = 0.30f)
            }
        }
    }

    private fun playSweep(startHz: Double, endHz: Double, durationMs: Int, volume: Float) {
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            if (count <= 0) return@launch
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count
                val freq = startHz + (endHz - startHz) * progress
                val envelope = exp(-progress * 3.5)
                phase += 2.0 * PI * freq / sampleRate
                val sample = sin(phase) * envelope * volume
                pcm[i] = (sample * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            writePcm(pcm, sampleRate)
        }
    }

    private suspend fun playToneSync(freqHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        if (count <= 0) return
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val attack = (i / (sampleRate * 0.005)).coerceAtMost(1.0)
            val decay = exp(-progress * 3.2)
            val wave = sin(2.0 * PI * freqHz * i / sampleRate) * 0.8 +
                sin(4.0 * PI * freqHz * i / sampleRate) * 0.2
            val sample = wave * attack * decay * volume
            pcm[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        writePcm(pcm, sampleRate)
    }

    private suspend fun writePcm(pcm: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L) / sampleRate + 20L
            delay(sleepMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/muted environments
        } finally {
            runCatching {
                track?.stop()
            }
            runCatching {
                track?.release()
            }
        }
    }
}
