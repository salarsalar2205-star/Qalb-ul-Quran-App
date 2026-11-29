package com.example.ui.tasbeeh

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Generates and plays ultra-soft, low-latency synthesized PCM click and milestone chime sounds
 * via AudioTrack MODE_STATIC. All audio hardware calls are safely guarded so devices or previews
 * without audio output never throw.
 */
class TasbeehSoundPlayer {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val released = AtomicBoolean(false)

    private var clickTrack: AudioTrack? = null
    private var milestoneTrack: AudioTrack? = null

    fun play(isMilestone: Boolean) {
        if (released.get()) return
        runCatching {
            executor.execute {
                if (released.get()) return@execute
                runCatching {
                    val track = if (isMilestone) {
                        milestoneTrack ?: createStaticTrack(generateMilestoneChimePcm()).also {
                            milestoneTrack = it
                        }
                    } else {
                        clickTrack ?: createStaticTrack(generateSoftClickPcm()).also {
                            clickTrack = it
                        }
                    } ?: return@runCatching

                    if (track.state != AudioTrack.STATE_INITIALIZED) return@runCatching
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.pause()
                    }
                    track.flush()
                    track.stop()
                    track.reloadStaticData()
                    track.play()
                }
            }
        }
    }

    fun release() {
        if (!released.compareAndSet(false, true)) return
        runCatching {
            executor.execute {
                runCatching { clickTrack?.release() }
                runCatching { milestoneTrack?.release() }
                clickTrack = null
                milestoneTrack = null
            }
            executor.shutdown()
        }
    }

    private fun createStaticTrack(samples: ShortArray): AudioTrack? {
        return runCatching {
            val byteSize = samples.size * 2
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE_HZ)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return null
            }
            track.write(samples, 0, samples.size)
            track
        }.getOrNull()
    }

    companion object {
        const val SAMPLE_RATE_HZ = 22050

        /**
         * Produces a soft ~22ms tactile bead-click waveform with smooth attack and exponential decay.
         */
        fun generateSoftClickPcm(): ShortArray {
            val durationSamples = (SAMPLE_RATE_HZ * 0.022).roundToInt()
            val pcm = ShortArray(durationSamples)
            val attackSamples = (SAMPLE_RATE_HZ * 0.0015).coerceAtLeast(1.0)
            for (i in 0 until durationSamples) {
                val t = i.toDouble() / SAMPLE_RATE_HZ
                val attack = (i / attackSamples).coerceIn(0.0, 1.0)
                val envelope = attack * exp(-t / 0.0045)
                val wave = 0.72 * sin(2.0 * PI * 920.0 * t) + 0.28 * sin(2.0 * PI * 1840.0 * t)
                val sample = (wave * envelope * 0.20 * Short.MAX_VALUE)
                    .roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[i] = sample.toShort()
            }
            return pcm
        }

        /**
         * Produces a gentle ~120ms two-note warm chime for 33/66/100 and goal milestones.
         */
        fun generateMilestoneChimePcm(): ShortArray {
            val durationSamples = (SAMPLE_RATE_HZ * 0.120).roundToInt()
            val pcm = ShortArray(durationSamples)
            val secondNoteStart = 0.048
            for (i in 0 until durationSamples) {
                val t = i.toDouble() / SAMPLE_RATE_HZ
                val firstEnv = (i / (SAMPLE_RATE_HZ * 0.002)).coerceIn(0.0, 1.0) * exp(-t / 0.018)
                val firstWave = sin(2.0 * PI * 880.0 * t) * firstEnv * 0.55

                val secondWave = if (t >= secondNoteStart) {
                    val t2 = t - secondNoteStart
                    val secondEnv = (t2 / 0.002).coerceIn(0.0, 1.0) * exp(-t2 / 0.024)
                    sin(2.0 * PI * 1318.5 * t2) * secondEnv * 0.65
                } else {
                    0.0
                }

                val sample = ((firstWave + secondWave) * 0.22 * Short.MAX_VALUE)
                    .roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[i] = sample.toShort()
            }
            return pcm
        }
    }
}
