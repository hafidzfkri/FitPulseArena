package com.example.fitpulsearena

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSessionCalculatorTest {

    @Test
    fun `buatWav generates valid 44-byte RIFF WAVE PCM 16-bit mono header and sample payload`() {
        val wavBytes = NadaGenerator.buatWav(frekuensi = 523.25, durasiDetik = 0.25)
        val expectedSamples = (44100 * 0.25).toInt()
        val expectedDataBytes = expectedSamples * 2

        assertEquals(44 + expectedDataBytes, wavBytes.size)
        assertEquals("RIFF", String(wavBytes.copyOfRange(0, 4)))
        assertEquals("WAVE", String(wavBytes.copyOfRange(8, 12)))
        assertEquals("fmt ", String(wavBytes.copyOfRange(12, 16)))
        assertEquals("data", String(wavBytes.copyOfRange(36, 40)))

        val headerBuf = ByteBuffer.wrap(wavBytes, 0, 44).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(36 + expectedDataBytes, headerBuf.getInt(4))
        assertEquals(1.toShort(), headerBuf.getShort(20)) // AudioFormat = 1 (PCM)
        assertEquals(1.toShort(), headerBuf.getShort(22)) // NumChannels = 1 (Mono)
        assertEquals(44100, headerBuf.getInt(24))         // SampleRate = 44100 Hz
        assertEquals(16.toShort(), headerBuf.getShort(34)) // BitsPerSample = 16-bit
        assertEquals(expectedDataBytes, headerBuf.getInt(40))
    }

    @Test
    fun `calculateXpEarned follows deterministic 100 plus 10 per set formula`() {
        assertEquals(0, WorkoutSessionCalculator.calculateXpEarned(0))
        assertEquals(110, WorkoutSessionCalculator.calculateXpEarned(1))
        assertEquals(220, WorkoutSessionCalculator.calculateXpEarned(12))
    }

    @Test
    fun `parseValidReps accepts positive reps within realistic bounds and rejects invalid input`() {
        assertNull(WorkoutSessionCalculator.parseValidReps(""))
        assertNull(WorkoutSessionCalculator.parseValidReps("0"))
        assertNull(WorkoutSessionCalculator.parseValidReps("-5"))
        assertNull(WorkoutSessionCalculator.parseValidReps("abc"))
        assertEquals(10, WorkoutSessionCalculator.parseValidReps(" 10 "))
    }

    @Test
    fun `computeElapsedMinutes and formatCountdown produce clean tabular values`() {
        assertEquals(1, WorkoutSessionCalculator.computeElapsedMinutes(1_000L, 15_000L))
        assertEquals(42, WorkoutSessionCalculator.computeElapsedMinutes(0L, 42L * 60_000L))
        assertEquals("01:00", WorkoutSessionCalculator.formatCountdown(60))
        assertEquals("00:09", WorkoutSessionCalculator.formatCountdown(9))
        assertEquals("00:00", WorkoutSessionCalculator.formatCountdown(-3))

        val share = WorkoutSessionCalculator.buildShareText(
            workoutTitle = "Upper Body Foundation",
            durationMinutes = 38,
            completedSets = 12,
            totalReps = 126,
            xpEarned = 220
        )
        assertTrue(share.contains("Upper Body Foundation"))
        assertTrue(share.contains("220 XP"))
    }
}
