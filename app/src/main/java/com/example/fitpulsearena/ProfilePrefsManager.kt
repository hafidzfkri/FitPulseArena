package com.example.fitpulsearena

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pengelola terpusat penyimpanan lokal profil atlet & target latihan menggunakan
 * SharedPreferences dan SimpleDateFormat (Praktek_6 Sec 06 & Sec 09).
 */
class ProfilePrefsManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveProfile(
        name: String,
        weightKgInput: String,
        heightCmInput: String,
        weeklyGoal: Int,
        focusUpper: Boolean,
        focusLower: Boolean,
        focusCore: Boolean,
        defaultRestSeconds: Int,
        autoStartRest: Boolean
    ) {
        prefs.edit()
            .putString(KEY_NAME, name.trim())
            .putString(KEY_WEIGHT_KG, weightKgInput.trim())
            .putString(KEY_HEIGHT_CM, heightCmInput.trim())
            .putInt(KEY_WEEKLY_GOAL, weeklyGoal)
            .putBoolean(KEY_FOCUS_UPPER, focusUpper)
            .putBoolean(KEY_FOCUS_LOWER, focusLower)
            .putBoolean(KEY_FOCUS_CORE, focusCore)
            .putInt(KEY_DEFAULT_REST_SEC, defaultRestSeconds)
            .putBoolean(KEY_AUTO_START_REST, autoStartRest)
            .putLong(KEY_LAST_UPDATED_MILLIS, System.currentTimeMillis())
            .apply()
    }

    fun getName(): String =
        prefs.getString(KEY_NAME, DEFAULT_NAME).orEmpty().ifBlank { DEFAULT_NAME }

    fun getWeightInput(): String = prefs.getString(KEY_WEIGHT_KG, "68").orEmpty()

    fun getHeightInput(): String = prefs.getString(KEY_HEIGHT_CM, "172").orEmpty()

    fun getWeeklyGoal(): Int = prefs.getInt(KEY_WEEKLY_GOAL, 3)

    fun isFocusUpper(): Boolean = prefs.getBoolean(KEY_FOCUS_UPPER, true)

    fun isFocusLower(): Boolean = prefs.getBoolean(KEY_FOCUS_LOWER, true)

    fun isFocusCore(): Boolean = prefs.getBoolean(KEY_FOCUS_CORE, false)

    fun getDefaultRestSeconds(): Int = prefs.getInt(KEY_DEFAULT_REST_SEC, 60)

    fun isAutoStartRestEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_START_REST, true)

    fun getLastUpdatedMillis(): Long = prefs.getLong(KEY_LAST_UPDATED_MILLIS, 0L)

    fun formatLastUpdated(): String? {
        val millis = getLastUpdatedMillis()
        if (millis <= 0L) return null
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    fun resetProfile() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "profile_prefs"
        private const val DEFAULT_NAME = "Raka Pratama"

        private const val KEY_NAME = "athlete_name"
        private const val KEY_WEIGHT_KG = "weight_kg"
        private const val KEY_HEIGHT_CM = "height_cm"
        private const val KEY_WEEKLY_GOAL = "weekly_goal"
        private const val KEY_FOCUS_UPPER = "focus_upper"
        private const val KEY_FOCUS_LOWER = "focus_lower"
        private const val KEY_FOCUS_CORE = "focus_core"
        private const val KEY_DEFAULT_REST_SEC = "default_rest_sec"
        private const val KEY_AUTO_START_REST = "auto_start_rest"
        private const val KEY_LAST_UPDATED_MILLIS = "last_updated_millis"
    }
}
