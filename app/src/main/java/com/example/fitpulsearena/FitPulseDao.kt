package com.example.fitpulsearena

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak akses database Room FitPulse Arena (Praktek_13: @Dao, Flow, @Insert, & LIKE).
 */
@Dao
interface FitPulseDao {

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query(
        """
        SELECT * FROM exercises
        WHERE name LIKE :keyword
           OR target_muscle LIKE :keyword
           OR category LIKE :keyword
        ORDER BY name ASC
        """
    )
    suspend fun searchExercises(keyword: String): List<ExerciseEntity>

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Insert
    suspend fun insertAllExercises(exercises: List<ExerciseEntity>)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int

    @Query("SELECT * FROM workout_sessions ORDER BY completed_at DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearAllSessions()
}
