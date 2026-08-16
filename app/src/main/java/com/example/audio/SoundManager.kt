package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

object SoundManager {
    var isMuted: Boolean = false
    private val scope = CoroutineScope(Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    private fun playPcm(samples: ShortArray) {
        if (isMuted) return
        scope.launch {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                // Sleep until finished, then release
                val durationMs = (samples.size.toFloat() / SAMPLE_RATE * 1000).toLong()
                kotlinx.coroutines.delay(durationMs + 50)
                track.release()
            } catch (e: Exception) {
                // Ignore audio errors gracefully
            }
        }
    }

    fun playShoot() {
        // Rocket launch whoosh / pitch drop
        val duration = 0.22f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 480f - (t / duration) * 320f
            val envelope = (1f - (t / duration))
            val s = sin(2.0 * PI * freq * t).toFloat() * envelope
            samples[i] = (s * 24000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playExplosion(isNuke: Boolean = false) {
        // Multi-frequency rumble + white noise explosion
        val duration = if (isNuke) 0.65f else 0.38f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        val rand = Random(42)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val decay = exp(-t * (if (isNuke) 5.0 else 9.0)).toFloat()
            val rumble = sin(2.0 * PI * (60.0 + (1.0 - t / duration) * 40.0) * t).toFloat()
            val noise = (rand.nextFloat() * 2f - 1f) * 0.7f
            val sampleVal = (rumble * 0.5f + noise * 0.5f) * decay
            samples[i] = (sampleVal * 28000).toInt().coerceIn(-32767, 32767).toShort()
        }
        playPcm(samples)
    }

    fun playLaser() {
        // High frequency zapping chirp
        val duration = 0.18f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 1800f - (t / duration) * 1400f
            val env = (1f - t / duration)
            val s = sin(2.0 * PI * freq * t).toFloat() * env
            samples[i] = (s * 22000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playBounce() {
        val duration = 0.08f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 350f + (t / duration) * 200f
            val env = (1f - t / duration)
            val s = sin(2.0 * PI * freq * t).toFloat() * env
            samples[i] = (s * 18000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playHit() {
        // Impact punch
        val duration = 0.14f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 160f - (t / duration) * 80f
            val env = exp(-t * 18f).toFloat()
            val s = sin(2.0 * PI * freq * t).toFloat() * env
            samples[i] = (s * 26000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playTeleport() {
        // Sci-fi rising pitch
        val duration = 0.28f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 200f + (t / duration) * 800f
            val env = sin((t / duration) * PI).toFloat()
            val s = sin(2.0 * PI * freq * t).toFloat() * env
            samples[i] = (s * 20000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playHeal() {
        // High harmonic chime
        val duration = 0.35f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = 523.25f // C5
            val freq2 = 659.25f // E5
            val env = (1f - t / duration)
            val s = (sin(2.0 * PI * freq * t) * 0.5 + sin(2.0 * PI * freq2 * t) * 0.5).toFloat() * env
            samples[i] = (s * 22000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playClick() {
        val duration = 0.03f
        val numSamples = (duration * SAMPLE_RATE).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toFloat() / SAMPLE_RATE
            val s = sin(2.0 * PI * 800f * t).toFloat() * (1f - t / duration)
            samples[i] = (s * 15000).toInt().toShort()
        }
        playPcm(samples)
    }

    fun playVictory() {
        // Arpeggio fanfare
        scope.launch {
            val notes = listOf(440f, 554.37f, 659.25f, 880f)
            for (freq in notes) {
                val duration = 0.16f
                val numSamples = (duration * SAMPLE_RATE).toInt()
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toFloat() / SAMPLE_RATE
                    val env = (1f - t / duration)
                    val s = sin(2.0 * PI * freq * t).toFloat() * env
                    samples[i] = (s * 20000).toInt().toShort()
                }
                playPcm(samples)
                kotlinx.coroutines.delay(120)
            }
        }
    }
}
