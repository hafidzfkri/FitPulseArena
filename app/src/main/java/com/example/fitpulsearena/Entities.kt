package com.example.fitpulsearena

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabel Room 1: Kamus gerakan latihan (Praktek_13: @Entity & @PrimaryKey).
 */
@Entity(
    tableName = "exercises",
    indices = [Index(value = ["name"])]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    @ColumnInfo(name = "target_muscle") val targetMuscle: String,
    val equipment: String,
    val difficulty: String,
    @ColumnInfo(name = "default_sets") val defaultSets: Int = 3,
    @ColumnInfo(name = "default_reps") val defaultReps: Int = 10,
    val instructions: String
)

/**
 * Tabel Room 2: Riwayat sesi latihan yang telah diselesaikan pengguna.
 */
@Entity(
    tableName = "workout_sessions",
    indices = [
        Index(value = ["completed_at"]),
        Index(value = ["date_key"])
    ]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "workout_title") val workoutTitle: String,
    @ColumnInfo(name = "duration_minutes") val durationMinutes: Int,
    @ColumnInfo(name = "completed_sets") val completedSets: Int,
    @ColumnInfo(name = "total_reps") val totalReps: Int,
    @ColumnInfo(name = "xp_earned") val xpEarned: Int,
    @ColumnInfo(name = "summary_note") val summaryNote: String,
    @ColumnInfo(name = "date_key") val dateKey: String,
    @ColumnInfo(name = "completed_at") val completedAt: Long
)
