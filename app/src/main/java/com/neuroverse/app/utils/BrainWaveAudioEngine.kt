package com.neuroverse.app.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

enum class BrainWaveMode(
    val title: String,
    val beatHz: Double,
    val baseHz: Double,
    val benefit: String
) {
    GAMMA_40("40Hz Gamma", 40.0, 200.0, "Deep Focus, Peak Problem-Solving & Alertness"),
    ALPHA_10("10Hz Alpha", 10.0, 200.0, "Calm Memory Retention & Relaxed English Study"),
    THETA_6("6Hz Theta", 6.0, 180.0, "Creative Flow, Visualization & Mental Recharge")
}

/**
 * Real offline Stereo Binaural Beats synthesizer using Android AudioTrack.
 * Plays slightly different pure sine frequencies in Left vs Right ear to create
 * a gentle, soothing 40Hz / 10Hz / 6Hz rhythmic pulse (headphones recommended).
 */
object BrainWaveAudioEngine {
    @Volatile
    private var isPlaying = false
    private var workerThread: Thread? = null

    fun start(mode: BrainWaveMode) {
        stop()
        isPlaying = true
        workerThread = thread(start = true, isDaemon = true, name = "NeuroWaveSynth") {
            val sampleRate = 22050
            val bufferFrames = 2048
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferFrames * 4)

            val track = try {
                AudioTrack.Builder()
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
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                isPlaying = false
                return@thread
            }

            try {
                val pcm = ShortArray(bufferFrames * 2)
                var phaseL = 0.0
                var phaseR = 0.0
                val stepL = 2.0 * PI * mode.baseHz / sampleRate
                val stepR = 2.0 * PI * (mode.baseHz + mode.beatHz) / sampleRate
                val amplitude = 4200.0 // Gentle comfortable volume

                track.play()
                while (isPlaying) {
                    for (i in 0 until bufferFrames) {
                        pcm[i * 2] = (sin(phaseL) * amplitude).toInt().toShort()
                        pcm[i * 2 + 1] = (sin(phaseR) * amplitude).toInt().toShort()
                        phaseL += stepL
                        phaseR += stepR
                        if (phaseL > 2.0 * PI) phaseL -= 2.0 * PI
                        if (phaseR > 2.0 * PI) phaseR -= 2.0 * PI
                    }
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Exception) {
                // Stop gracefully on audio interruption
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun stop() {
        isPlaying = false
        try {
            workerThread?.join(150)
        } catch (_: Exception) {
        }
        workerThread = null
    }
}
