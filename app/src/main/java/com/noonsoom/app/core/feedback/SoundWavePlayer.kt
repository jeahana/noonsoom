package com.noonsoom.app.core.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.PI
import kotlin.math.sin

@Singleton
class SoundWavePlayer @Inject constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playSoftWave(frequencyHz: Double = 528.0, durationMs: Int = 260) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val sampleCount = (sampleRate * durationMs) / 1000
                val samples = ShortArray(sampleCount)
                for (i in 0 until sampleCount) {
                    val t = i.toDouble() / sampleRate
                    val progress = i.toDouble() / sampleCount
                    // 부드러운 페이드 인/아웃 엔벨로프
                    val envelope = sin(PI * progress)
                    val wave = sin(2.0 * PI * frequencyHz * t) * envelope
                    samples[i] = (wave * Short.MAX_VALUE * 0.25).toInt().toShort()
                }

                val bufferSize = samples.size * 2
                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                try {
                    track.write(samples, 0, samples.size)
                    track.play()
                    delay(durationMs.toLong() + 40L)
                } finally {
                    runCatching { track.stop() }
                    runCatching { track.release() }
                }
            }
        }
    }

    fun playNearCue() = playSoftWave(frequencyHz = 440.0, durationMs = 220)
    fun playFarCue() = playSoftWave(frequencyHz = 660.0, durationMs = 280)
    fun playSoftLowCue() = playSoftWave(frequencyHz = 392.0, durationMs = 240)
    fun playSoftHighCue() = playSoftWave(frequencyHz = 622.25, durationMs = 220)
    fun playCompleteCue() {
        scope.launch {
            playSoftWave(frequencyHz = 523.25, durationMs = 180)
            delay(160L)
            playSoftWave(frequencyHz = 659.25, durationMs = 260)
        }
    }
}
