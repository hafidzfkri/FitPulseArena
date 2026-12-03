package com.example.fitpulsearena

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Kalkulator deterministik & validator input untuk sesi latihan aktif dan ringkasan progres
 * (Praktek_1, Praktek_4, & PROGRESSION_SYSTEM.md).
 */
object WorkoutSessionCalculator {

    private const val SEVEN_DAYS_MILLIS = 7L * 24L * 60L * 60L * 1_000L

    fun calculateXpEarned(completedSets: Int): Int {
        if (completedSets <= 0) return 0
        return 100 + (completedSets * 10)
    }

    fun parseValidReps(rawInput: String): Int? {
        val parsed = rawInput.trim().toIntOrNull() ?: return null
        return parsed.takeIf { it in 1..500 }
    }

    fun parseValidWeightKg(rawInput: String): Double? {
        val parsed = rawInput.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return parsed.takeIf { it in 0.0..500.0 }
    }

    fun stepWeightKg(currentRaw: String, deltaKg: Double): String {
        val current = currentRaw.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
        val next = (current + deltaKg).coerceIn(0.0, 500.0)
        return if (next % 1.0 == 0.0) {
            next.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", next)
        }
    }

    fun stepReps(currentRaw: String, deltaReps: Int): String {
        val current = currentRaw.trim().toIntOrNull() ?: 10
        val next = (current + deltaReps).coerceIn(1, 500)
        return next.toString()
    }

    fun computeRestTrackProgressPermille(remainingMillis: Long, totalMillis: Long): Int {
        if (totalMillis <= 0L) return 0
        val clamped = remainingMillis.coerceIn(0L, totalMillis)
        return ((clamped * 1_000L) / totalMillis).toInt()
    }

    fun computeElapsedMinutes(startEpochMillis: Long, endEpochMillis: Long): Int {
        val elapsedMillis = (endEpochMillis - startEpochMillis).coerceAtLeast(0L)
        return (elapsedMillis / 60_000L).toInt().coerceAtLeast(1)
    }

    fun formatCountdown(secondsRemaining: Int): String {
        val clamped = secondsRemaining.coerceAtLeast(0)
        val minutes = clamped / 60
        val seconds = clamped % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    fun formatDateKey(epochMillis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMillis))
    }

    fun formatDisplayDate(epochMillis: Long): String {
        return SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()).format(Date(epochMillis))
    }

    fun countSessionsInLast7Days(
        sessions: List<WorkoutSessionEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        val cutoff = nowMillis - SEVEN_DAYS_MILLIS
        return sessions.count { it.completedAt in cutoff..nowMillis }
    }

    fun buildShareText(
        workoutTitle: String,
        durationMinutes: Int,
        completedSets: Int,
        totalReps: Int,
        xpEarned: Int
    ): String = buildString {
        appendLine("FitPulse Arena — Sesi Selesai")
        appendLine("Program  : $workoutTitle")
        appendLine("Durasi   : $durationMinutes menit")
        appendLine("Volume   : $completedSets set · $totalReps repetisi")
        append("Reward   : +$xpEarned XP")
    }
}
