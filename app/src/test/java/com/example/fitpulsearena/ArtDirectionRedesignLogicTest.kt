package com.example.fitpulsearena

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArtDirectionRedesignLogicTest {

    private fun epochAt(year: Int, monthOneBased: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 17)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun sessionOn(id: Int, year: Int, month: Int, day: Int): WorkoutSessionEntity {
        val ts = epochAt(year, month, day)
        return WorkoutSessionEntity(
            id = id,
            workoutTitle = "Upper Body Foundation",
            durationMinutes = 40,
            completedSets = 12,
            totalReps = 120,
            xpEarned = 220,
            summaryNote = "12 set selesai",
            dateKey = WorkoutSessionCalculator.formatDateKey(ts),
            completedAt = ts
        )
    }

    @Test
    fun `computeEightWeekSessionCounts buckets sessions oldest to current Monday-Sunday week`() {
        // Reference: Sunday 29 Nov 2026 (Current week = Mon 23 Nov .. Sun 29 Nov -> index 7)
        val refMillis = epochAt(2026, 11, 29)
        val sessions = listOf(
            sessionOn(1, 2026, 11, 23), // Current week (index 7)
            sessionOn(2, 2026, 11, 25), // Current week (index 7)
            sessionOn(3, 2026, 11, 28), // Current week (index 7)
            sessionOn(4, 2026, 11, 17), // 1 week ago: Tue 17 Nov (index 6)
            sessionOn(5, 2026, 10, 5),  // 7 weeks ago: Mon 5 Oct (index 0)
            sessionOn(6, 2026, 9, 28)   // 8 weeks ago: out of 8-week window (ignored)
        )

        val buckets = ProgressionHelper.computeEightWeekSessionCounts(sessions, refMillis)

        assertEquals(8, buckets.size)
        assertEquals(listOf(1, 0, 0, 0, 0, 0, 1, 3), buckets)
    }

    @Test
    fun `filterExercisesByFocus filters by category group and search keyword`() {
        val all = ExerciseLibraryHelper.seedExercises()

        val upperOnly = ExerciseLibraryHelper.filterExercisesByFocus(
            exercises = all,
            focusFilter = ExerciseLibraryHelper.FILTER_UPPER,
            searchQuery = ""
        )
        assertEquals(4, upperOnly.size)

        val lowerBarbell = ExerciseLibraryHelper.filterExercisesByFocus(
            exercises = all,
            focusFilter = ExerciseLibraryHelper.FILTER_LOWER,
            searchQuery = "barbell"
        )
        assertEquals(2, lowerBarbell.size)

        val coreOnly = ExerciseLibraryHelper.filterExercisesByFocus(
            exercises = all,
            focusFilter = ExerciseLibraryHelper.FILTER_CORE,
            searchQuery = ""
        )
        assertEquals(3, coreOnly.size) // Plank Hold + 2 Conditioning/Core movements
    }

    @Test
    fun `compoundThumbnailKey assigns imagery selectively only to primary compound lifts`() {
        assertEquals("bench", ExerciseLibraryHelper.compoundThumbnailKey("Barbell Bench Press"))
        assertEquals("squat", ExerciseLibraryHelper.compoundThumbnailKey("Barbell Back Squat"))
        assertEquals("deadlift", ExerciseLibraryHelper.compoundThumbnailKey("Romanian Deadlift"))
        assertNull(ExerciseLibraryHelper.compoundThumbnailKey("Plank Hold"))
        assertNull(ExerciseLibraryHelper.compoundThumbnailKey("Mountain Climbers"))
    }

    @Test
    fun `weight and reps steppers and linear rest track progress behave deterministically`() {
        assertNull(WorkoutSessionCalculator.parseValidWeightKg("-5"))
        assertEquals(80.0, WorkoutSessionCalculator.parseValidWeightKg("80") ?: -1.0, 0.001)
        assertEquals("82.5", WorkoutSessionCalculator.stepWeightKg("80", 2.5))
        assertEquals("0", WorkoutSessionCalculator.stepWeightKg("0", -2.5))
        assertEquals("11", WorkoutSessionCalculator.stepReps("10", 1))
        assertEquals("1", WorkoutSessionCalculator.stepReps("1", -1))

        assertEquals(1000, WorkoutSessionCalculator.computeRestTrackProgressPermille(60_000L, 60_000L))
        assertEquals(500, WorkoutSessionCalculator.computeRestTrackProgressPermille(30_000L, 60_000L))
        assertEquals(0, WorkoutSessionCalculator.computeRestTrackProgressPermille(0L, 60_000L))
    }

    @Test
    fun `MotionHelper resolves zero duration when system reduced motion is active`() {
        assertEquals(0L, MotionHelper.resolveDurationMillis(baseDurationMs = 240L, animatorDurationScale = 0f))
        assertEquals(240L, MotionHelper.resolveDurationMillis(baseDurationMs = 240L, animatorDurationScale = 1f))
        assertEquals(820L, MotionHelper.resolveDurationMillis(baseDurationMs = 820L, animatorDurationScale = 1f))
        assertEquals(0L, MotionHelper.resolveDurationMillis(baseDurationMs = 400L, animatorDurationScale = 0f))
    }

    @Test
    fun `MotionHelper caps staggered card entrance at maximum 5 elements`() {
        assertEquals(0, MotionHelper.capStaggerCount(0))
        assertEquals(4, MotionHelper.capStaggerCount(4))
        assertEquals(5, MotionHelper.capStaggerCount(5))
        assertEquals(5, MotionHelper.capStaggerCount(9))
    }
}
