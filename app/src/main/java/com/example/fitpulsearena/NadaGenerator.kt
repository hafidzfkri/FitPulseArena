package com.example.fitpulsearena

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Definisi sinyal audio pendek untuk umpan balik sesi latihan.
 */
data class AudioCue(
    val name: String,
    val frequencyHz: Double,
    val durationSeconds: Double
)

/**
 * Generator berkas audio WAV 16-bit PCM Mono 44.1kHz secara programatik tanpa file aset
 * untuk dimuat ke SoundPool berlatensi rendah (Praktek_12 Sec 05).
 */
object NadaGenerator {

    private const val SAMPLE_RATE = 44100

    val CUE_SET_DONE = AudioCue("set_done", 523.25, 0.22)             // C5: Set dicatat
    val CUE_REST_FINISH = AudioCue("rest_finish", 659.25, 0.35)       // E5: Istirahat selesai
    val CUE_WORKOUT_COMPLETE = AudioCue("workout_complete", 783.99, 0.50) // G5: Latihan tuntas

    val ALL_CUES: List<AudioCue> = listOf(
        CUE_SET_DONE,
        CUE_REST_FINISH,
        CUE_WORKOUT_COMPLETE
    )

    fun buatWav(frekuensi: Double, durasiDetik: Double = 0.35): ByteArray {
        val jumlah = (SAMPLE_RATE * durasiDetik).toInt()
        val data = ByteBuffer.allocate(jumlah * 2).order(ByteOrder.LITTLE_ENDIAN)

        for (i in 0 until jumlah) {
            val t = i.toDouble() / SAMPLE_RATE
            val amplop = min(1.0, i / 400.0) * min(1.0, (jumlah - i) / 1600.0) * exp(-2.2 * t)
            val nilai = sin(2.0 * PI * frekuensi * t) * amplop * 0.65
            data.putShort((nilai * Short.MAX_VALUE).toInt().toShort())
        }

        // Header RIFF/WAVE standar 44 byte (PCM 16-bit, Mono, 44.100 Hz)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray())
            .putInt(36 + data.capacity())
            .put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
            .putInt(16)
            .putShort(1)
            .putShort(1)
        header.putInt(SAMPLE_RATE)
            .putInt(SAMPLE_RATE * 2)
            .putShort(2)
            .putShort(16)
        header.put("data".toByteArray())
            .putInt(data.capacity())

        return header.array() + data.array()
    }

    fun simpanWav(folder: File, cue: AudioCue): File {
        val safeName = cue.name.replace("#", "s")
        val file = File(folder, "$safeName.wav")
        file.writeBytes(buatWav(cue.frequencyHz, cue.durationSeconds))
        return file
    }
}
