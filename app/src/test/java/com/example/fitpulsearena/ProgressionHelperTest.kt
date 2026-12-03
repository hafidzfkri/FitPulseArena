package com.example.fitpulsearena

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionHelperTest {

    private fun buildTimestamp(year: Int, monthOneBased: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun sampleSession(
        id: Int,
        dateKey: String,
        completedSets: Int = 10,
        durationMinutes: Int = 35,
        xpEarned: Int = 200,
        completedAt: Long = 1_700_000_000_000L
    ) = WorkoutSessionEntity(
        id = id,
        workoutTitle = "Upper Body Foundation",
        durationMinutes = durationMinutes,
        completedSets = completedSets,
        totalReps = completedSets * 10,
        xpEarned = xpEarned,
        summaryNote = "$completedSets set selesai",
        dateKey = dateKey,
        completedAt = completedAt
    )

    @Test
    fun `empty session list yields Level 1 zero XP and all milestones locked`() {
        val refSunday = buildTimestamp(2026, 11, 29)
        val snapshot = ProgressionHelper.evaluate(emptyList(), refSunday)

        assertEquals(0, snapshot.totalCompletedWorkouts)
        assertEquals(0, snapshot.currentWeekSessionCount)
        assertEquals(listOf(false, false, false, false, false, false, false), snapshot.activeDayFlagsMondayFirst)
        assertFalse(snapshot.isWeeklyChallengeCompleted)
        assertEquals(0, snapshot.totalXp)
        assertEquals(1, snapshot.currentLevel)
        assertEquals(0, snapshot.xpInCurrentLevel)
        assertFalse(snapshot.unlockedFirstPulse)
        assertFalse(snapshot.unlockedWeeklyFinisher)
        assertFalse(snapshot.unlockedDedicatedAthlete)
    }

    @Test
    fun `completing 3 sessions in Monday-Sunday week awards 150 bonus XP levels up and unlocks Weekly Finisher`() {
        // Minggu 23 Nov 2026 (Senin) s.d. 29 Nov 2026 (Minggu)
        val refSunday = buildTimestamp(2026, 11, 29)
        val sessions = listOf(
            sampleSession(id = 1, dateKey = "2026-11-23", completedSets = 10, xpEarned = 200), // Senin
            sampleSession(id = 2, dateKey = "2026-11-25", completedSets = 10, xpEarned = 200), // Rabu
            sampleSession(id = 3, dateKey = "2026-11-28", completedSets = 10, xpEarned = 200), // Sabtu
            sampleSession(id = 4, dateKey = "2026-11-16", completedSets = 5, xpEarned = 150)   // Minggu lalu
        )

        val snapshot = ProgressionHelper.evaluate(sessions, refSunday)

        assertEquals(4, snapshot.totalCompletedWorkouts)
        assertEquals(3, snapshot.currentWeekSessionCount)
        assertEquals(
            listOf(true, false, true, false, false, true, false),
            snapshot.activeDayFlagsMondayFirst
        )
        assertTrue(snapshot.isWeeklyChallengeCompleted)
        assertEquals(150, snapshot.weeklyChallengeBonusXp)
        // Total XP = (200 + 200 + 200 + 150) + 150 bonus = 900 XP -> Level (900/300)+1 = Level 4 (0 / 300 XP)
        assertEquals(900, snapshot.totalXp)
        assertEquals(4, snapshot.currentLevel)
        assertEquals(0, snapshot.xpInCurrentLevel)
        assertTrue(snapshot.unlockedFirstPulse)
        assertTrue(snapshot.unlockedWeeklyFinisher)
        // Total sets = 35 (>= 25) -> Dedicated Athlete unlocked!
        assertTrue(snapshot.unlockedDedicatedAthlete)
    }
}
