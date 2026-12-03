package com.example.fitpulsearena

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Singleton Room Database 2-Tabel untuk FitPulse Arena (Praktek_13: @Database, @Volatile, synchronized).
 */
@Database(
    entities = [ExerciseEntity::class, WorkoutSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FitPulseDatabase : RoomDatabase() {

    abstract fun fitPulseDao(): FitPulseDao

    companion object {
        @Volatile
        private var instance: FitPulseDatabase? = null

        fun getInstance(context: Context): FitPulseDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitPulseDatabase::class.java,
                    "fitpulse.db"
                ).build().also { instance = it }
            }
        }
    }
}
