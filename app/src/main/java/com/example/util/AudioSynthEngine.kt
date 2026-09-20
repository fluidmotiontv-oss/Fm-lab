package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.*
import kotlin.math.sin

object AudioSynthEngine {

    private const val SAMPLE_RATE = 22050
    private var audioTrack: AudioTrack? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    init {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBufferSize, 4096))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Play Kick Drum
    fun playKick() {
        scope.launch {
            val numSamples = (0.12 * SAMPLE_RATE).toInt()
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val freq = 160.0 * Math.exp(-t * 25.0) + 40.0
                val sampleValue = sin(2.0 * Math.PI * freq * t) * (1.0 - (t / 0.12))
                samples[i] = (sampleValue * 28000).toInt().toShort()
            }
            writeToAudioTrack(samples)
        }
    }

    // Play Snare Drum
    fun playSnare() {
        scope.launch {
            val numSamples = (0.12 * SAMPLE_RATE).toInt()
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val tone = sin(2.0 * Math.PI * 180.0 * t) * 0.4
                val noise = (Math.random() * 2.0 - 1.0) * 0.6
                val env = 1.0 - (t / 0.12)
                val sampleValue = (tone + noise) * env
                samples[i] = (sampleValue * 22000).toInt().toShort()
            }
            writeToAudioTrack(samples)
        }
    }

    // Play Hi-Hat
    fun playHiHat() {
        scope.launch {
            val numSamples = (0.05 * SAMPLE_RATE).toInt()
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val noise = (Math.random() * 2.0 - 1.0)
                val env = Math.exp(-t * 80.0)
                val sampleValue = noise * env
                samples[i] = (sampleValue * 18000).toInt().toShort()
            }
            writeToAudioTrack(samples)
        }
    }

    // Play Synth Wave Pad Note
    fun playSynthPad(freq: Double = 440.0) {
        scope.launch {
            val numSamples = (0.25 * SAMPLE_RATE).toInt()
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val s1 = sin(2.0 * Math.PI * freq * t) * 0.5
                val s2 = sin(2.0 * Math.PI * (freq * 1.25) * t) * 0.3 // Harmonic 3rd
                val env = sin(Math.PI * (t / 0.25)) // Bell curve envelope
                val sampleValue = (s1 + s2) * env
                samples[i] = (sampleValue * 20000).toInt().toShort()
            }
            writeToAudioTrack(samples)
        }
    }

    @Synchronized
    private fun writeToAudioTrack(samples: ShortArray) {
        try {
            audioTrack?.let { track ->
                if (track.state == AudioTrack.STATE_INITIALIZED) {
                    track.write(samples, 0, samples.size)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun release() {
        try {
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
