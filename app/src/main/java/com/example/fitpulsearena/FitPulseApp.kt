package com.example.fitpulsearena

import android.app.Application

/**
 * Subclass Application untuk menerapkan tema & bahasa tersimpan sebelum Activity pertama tampil
 * (Praktek_7 Sec 02b & Sec 10).
 */
class FitPulseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        SettingsManager.applyAppThemeAndLocale(this)
    }
}
