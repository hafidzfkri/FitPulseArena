package com.example.fitpulsearena

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Satu kelas terpusat untuk mengelola Bahasa (ID/EN), Mode Tampilan (Dark/Light),
 * Ukuran Teks (Small/Medium/Large), dan Pengingat Latihan (Praktek_7 Sec 07).
 */
class SettingsManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLanguage(): String = prefs.getString(KEY_LANGUAGE, LANG_ID) ?: LANG_ID

    fun setLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
    }

    fun getTheme(): String = prefs.getString(KEY_THEME, THEME_DARK) ?: THEME_DARK

    fun setTheme(theme: String) {
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    fun getTextSize(): String = prefs.getString(KEY_TEXT_SIZE, SIZE_MEDIUM) ?: SIZE_MEDIUM

    fun setTextSize(size: String) {
        prefs.edit().putString(KEY_TEXT_SIZE, size).apply()
    }

    fun isReminderEnabled(): Boolean = prefs.getBoolean(KEY_REMINDER, false)

    fun setReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDER, enabled).apply()
    }

    fun bodyTextSizeSp(): Float = ProfileValidator.bodySpForSize(getTextSize())

    fun titleTextSizeSp(): Float = ProfileValidator.titleSpForSize(getTextSize())

    fun buildActiveSummary(context: Context): String {
        val langLabel = context.getString(
            if (getLanguage() == LANG_EN) R.string.settings_short_en else R.string.settings_short_id
        )
        val themeLabel = context.getString(
            if (getTheme() == THEME_DARK) R.string.settings_short_dark else R.string.settings_short_light
        )
        val sizeLabel = context.getString(
            when (getTextSize()) {
                SIZE_SMALL -> R.string.settings_size_small
                SIZE_LARGE -> R.string.settings_size_large
                else -> R.string.settings_size_medium
            }
        )
        val reminderLabel = context.getString(
            if (isReminderEnabled()) R.string.settings_short_on else R.string.settings_short_off
        )
        return context.getString(
            R.string.settings_summary_format,
            langLabel,
            themeLabel,
            sizeLabel,
            reminderLabel
        )
    }

    fun resetSettings() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "pengaturan_app"

        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_TEXT_SIZE = "text_size"
        const val KEY_REMINDER = "notifikasi"

        const val LANG_ID = "id"
        const val LANG_EN = "en"

        const val THEME_DARK = "dark"
        const val THEME_LIGHT = "light"

        const val SIZE_SMALL = "small"
        const val SIZE_MEDIUM = "medium"
        const val SIZE_LARGE = "large"

        /**
         * Menerapkan tema dan bahasa secara idempoten agar bebas infinite recreate loop (Praktek_7).
         */
        fun applyAppThemeAndLocale(context: Context) {
            val settings = SettingsManager(context)

            val targetNightMode = if (settings.getTheme() == THEME_DARK) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            if (AppCompatDelegate.getDefaultNightMode() != targetNightMode) {
                AppCompatDelegate.setDefaultNightMode(targetNightMode)
            }

            val targetLang = settings.getLanguage()
            val currentLangTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            if (!currentLangTags.startsWith(targetLang, ignoreCase = true)) {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(targetLang)
                )
            }
        }
    }
}
