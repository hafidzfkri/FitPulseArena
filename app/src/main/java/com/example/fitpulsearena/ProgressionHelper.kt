package com.example.fitpulsearena

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Snapshot utuh seluruh progresi pengguna yang dievaluasi murni dari riwayat workout_sessions
 * (PROGRESSION_SYSTEM.md — Final Scope v2).
 */
data class ProgressionSnapshot(
    val totalCompletedWorkouts: Int,
    val totalDurationMinutes: Int,
    val totalCompletedSets: Int,
    val currentWeekSessionCount: Int,
    val activeDayFlagsMondayFirst: List<Boolean>,
    val isWeeklyChallengeCompleted: Boolean,
    val weeklyChallengeProgress: Int,
    val weeklyChallengeBonusXp: Int,
    val baseSessionsXp: Int,
    val totalXp: Int,
    val currentLevel: Int,
    val xpInCurrentLevel: Int,
    val xpPerLevel: Int,
    val unlockedFirstPulse: Boolean,
    val unlockedWeeklyFinisher: Boolean,
    val unlockedDedicatedAthlete: Boolean
)

/**
 * Evaluator deterministik untuk XP, Level (300 XP/level), 7-Day Weekly Strip (Senin–Minggu),
 * 1 Active Weekly Challenge (+150 XP), dan 3 Basic Achievements (Praktek_1 Collections & Logic).
 */
object ProgressionHelper {

    const val XP_PER_LEVEL = 300
    const val WEEKLY_CHALLENGE_TARGET = 3
    const val WEEKLY_CHALLENGE_REWARD_XP = 150

    fun currentWeekDateKeysMondayFirst(
        referenceMillis: Long = System.currentTimeMillis()
    ): List<String> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = referenceMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysSinceMonday = if (dayOfWeek == Calendar.SUNDAY) {
            6
        } else {
            dayOfWeek - Calendar.MONDAY
        }
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)

        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return List(7) { index ->
            if (index > 0) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            formatter.format(cal.time)
        }
    }

    /**
     * Menghitung jumlah sesi selesai pada 8 minggu kalender Senin–Minggu terakhir
     * secara berurutan dari minggu ke-7 lalu (indeks 0) hingga minggu berjalan (indeks 7).
     */
    fun computeEightWeekSessionCounts(
        sessions: List<WorkoutSessionEntity>,
        referenceMillis: Long = System.currentTimeMillis()
    ): List<Int> {
        val countsByDateKey = sessions.groupingBy { it.dateKey }.eachCount()
        val cal = Calendar.getInstance().apply {
            timeInMillis = referenceMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysSinceMonday = if (dayOfWeek == Calendar.SUNDAY) {
            6
        } else {
            dayOfWeek - Calendar.MONDAY
        }
        // Mundur ke Senin minggu berjalan, lalu mundur 7 minggu (49 hari) ke awal jendela 8 minggu
        cal.add(Calendar.DAY_OF_YEAR, -(daysSinceMonday + 49))

        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return List(8) {
            var weekSum = 0
            repeat(7) {
                val dateKey = formatter.format(cal.time)
                weekSum += countsByDateKey[dateKey] ?: 0
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            weekSum
        }
    }

    fun evaluate(
        sessions: List<WorkoutSessionEntity>,
        referenceMillis: Long = System.currentTimeMillis()
    ): ProgressionSnapshot {
        val weekKeys = currentWeekDateKeysMondayFirst(referenceMillis)
        val weekKeySet = weekKeys.toSet()

        val currentWeekSessions = sessions.filter { it.dateKey in weekKeySet }
        val activeDateSet = currentWeekSessions.map { it.dateKey }.toSet()
        val activeDayFlags = weekKeys.map { it in activeDateSet }

        val totalWorkouts = sessions.size
        val totalMinutes = sessions.sumOf { it.durationMinutes }
        val totalSets = sessions.sumOf { it.completedSets }
        val weeklyCount = currentWeekSessions.size

        val challengeCompleted = weeklyCount >= WEEKLY_CHALLENGE_TARGET
        val challengeBonusXp = if (challengeCompleted) WEEKLY_CHALLENGE_REWARD_XP else 0
        val baseXp = sessions.sumOf { it.xpEarned }
        val totalXp = baseXp + challengeBonusXp

        val currentLevel = (totalXp / XP_PER_LEVEL) + 1
        val xpInLevel = totalXp % XP_PER_LEVEL

        return ProgressionSnapshot(
            totalCompletedWorkouts = totalWorkouts,
            totalDurationMinutes = totalMinutes,
            totalCompletedSets = totalSets,
            currentWeekSessionCount = weeklyCount,
            activeDayFlagsMondayFirst = activeDayFlags,
            isWeeklyChallengeCompleted = challengeCompleted,
            weeklyChallengeProgress = weeklyCount.coerceAtMost(WEEKLY_CHALLENGE_TARGET),
            weeklyChallengeBonusXp = challengeBonusXp,
            baseSessionsXp = baseXp,
            totalXp = totalXp,
            currentLevel = currentLevel,
            xpInCurrentLevel = xpInLevel,
            xpPerLevel = XP_PER_LEVEL,
            unlockedFirstPulse = totalWorkouts >= 1,
            unlockedWeeklyFinisher = challengeCompleted,
            unlockedDedicatedAthlete = totalWorkouts >= 10 || totalSets >= 25
        )
    }
}
