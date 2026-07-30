package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundPlayer {
    private var audioTrack: AudioTrack? = null
    private var playJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playReminderSound(soundType: String, durationSec: Int = 10) {
        playAlarmSound(soundType, durationSec)
    }

    fun playAlarmSound(soundType: String, durationSec: Int = 25) {
        stop()
        playJob = scope.launch {
            val sampleRate = 44100
            val totalSamples = sampleRate * durationSec
            val bufferSize = sampleRate // 1 second chunks

            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val trackSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferSize * 2)

            val track = AudioTrack(
                attributes,
                format,
                trackSize,
                AudioTrack.MODE_STREAM,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )
            audioTrack = track
            track.play()

            var samplesGenerated = 0
            val buffer = ShortArray(bufferSize)

            while (isActive && samplesGenerated < totalSamples) {
                for (i in 0 until bufferSize) {
                    val t = (samplesGenerated + i).toDouble() / sampleRate
                    buffer[i] = generateSample(soundType, t)
                }
                val toWrite = minOf(bufferSize, totalSamples - samplesGenerated)
                track.write(buffer, 0, toWrite)
                samplesGenerated += toWrite
            }

            stop()
        }
    }

    fun playPreview(soundType: String) {
        playAlarmSound(soundType, durationSec = 3)
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        try {
            audioTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Exception) {
            // Ignore track release errors
        }
        audioTrack = null
    }

    private fun generateSample(soundType: String, t: Double): Short {
        val amp = 14000.0
        return when (soundType) {
            "urgent" -> {
                // Two-tone alternating square waves at 880/660 Hz
                val freq = if ((t * 4).toInt() % 2 == 0) 880.0 else 660.0
                val sine = sin(2.0 * Math.PI * freq * t)
                val square = if (sine >= 0) 1.0 else -1.0
                (amp * square * 0.7).toInt().toShort()
            }
            "schoolbell" -> {
                // Triangle wave with long resonance
                val freq = 750.0
                val phase = (t * freq) % 1.0
                val triangle = 4.0 * Math.abs(phase - 0.5) - 1.0
                val decay = Math.exp(-2.0 * (t % 0.5))
                (amp * triangle * decay).toInt().toShort()
            }
            "digital" -> {
                // 3 rising sine tones
                val step = (t * 3).toInt() % 3
                val freq = when (step) {
                    0 -> 523.25 // C5
                    1 -> 659.25 // E5
                    else -> 783.99 // G5
                }
                val sine = sin(2.0 * Math.PI * freq * t)
                (amp * sine * 0.8).toInt().toShort()
            }
            "rooster" -> {
                // Sawtooth sweep
                val mod = (t % 0.5) / 0.5
                val freq = 400.0 + mod * 400.0
                val phase = (t * freq) % 1.0
                val sawtooth = 2.0 * phase - 1.0
                (amp * sawtooth * 0.7).toInt().toShort()
            }
            "drum" -> {
                // Kick-snare pattern
                val beat = (t * 4).toInt() % 2
                val localT = (t * 4) % 1.0
                if (beat == 0) {
                    val kickFreq = 120.0 * Math.exp(-6.0 * localT) + 40.0
                    val sine = sin(2.0 * Math.PI * kickFreq * t) * Math.exp(-8.0 * localT)
                    (amp * 1.5 * sine).toInt().toShort()
                } else {
                    val noise = (Math.random() * 2.0 - 1.0) * Math.exp(-10.0 * localT)
                    (amp * noise * 0.8).toInt().toShort()
                }
            }
            "gentle" -> {
                // Tibetan bowl style sine layering
                val s1 = sin(2.0 * Math.PI * 432.0 * t)
                val s2 = sin(2.0 * Math.PI * 864.0 * t) * 0.3
                val s3 = sin(2.0 * Math.PI * 1296.0 * t) * 0.15
                val env = Math.exp(-0.5 * (t % 2.0))
                (amp * (s1 + s2 + s3) * env * 0.8).toInt().toShort()
            }
            "nature" -> {
                // Ocean waves (lowpass-filtered noise swell)
                val swell = (sin(2.0 * Math.PI * 0.25 * t) + 1.0) * 0.5
                val noise = (Math.random() * 2.0 - 1.0) * 0.4
                val tone = sin(2.0 * Math.PI * 180.0 * t) * 0.3
                (amp * (noise + tone) * swell).toInt().toShort()
            }
            else -> {
                val sine = sin(2.0 * Math.PI * 880.0 * t)
                (amp * sine * 0.7).toInt().toShort()
            }
        }
    }
}
