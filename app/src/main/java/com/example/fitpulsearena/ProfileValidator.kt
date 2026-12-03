package com.example.fitpulsearena

import kotlin.math.round

/**
 * Hasil validasi form profil & metrik tubuh.
 */
data class ProfileValidationResult(
    val isValid: Boolean,
    val cleanName: String = "",
    val weightKg: Double? = null,
    val heightCm: Double? = null,
    val calculatedBmi: Double? = null,
    val errorField: String? = null
)

/**
 * Validator murni untuk kalkulator BMI, pemetaan Spinner istirahat, validasi input form,
 * serta konversi ukuran teks dalam satuan sp (Praktek_1, Praktek_4, & Praktek_7).
 */
object ProfileValidator {

    fun calculateBmi(weightKg: Double, heightCm: Double): Double? {
        if (weightKg <= 0.0 || heightCm <= 0.0) return null
        val heightMeters = heightCm / 100.0
        val rawBmi = weightKg / (heightMeters * heightMeters)
        return round(rawBmi * 10.0) / 10.0
    }

    fun bmiCategoryCode(bmi: Double): String = when {
        bmi < 18.5 -> "UNDERWEIGHT"
        bmi < 25.0 -> "NORMAL"
        bmi < 30.0 -> "OVERWEIGHT"
        else -> "OBESE"
    }

    fun restSecondsForSpinnerIndex(index: Int): Int = when (index) {
        0 -> 30
        2 -> 90
        else -> 60
    }

    fun spinnerIndexForRestSeconds(seconds: Int): Int = when (seconds) {
        30 -> 0
        90 -> 2
        else -> 1
    }

    fun validateProfileInputs(
        name: String,
        weightInput: String,
        heightInput: String
    ): ProfileValidationResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return ProfileValidationResult(
                isValid = false,
                errorField = "NAME_REQUIRED"
            )
        }

        val wTrim = weightInput.trim()
        val hTrim = heightInput.trim()
        if (wTrim.isEmpty() && hTrim.isEmpty()) {
            return ProfileValidationResult(
                isValid = true,
                cleanName = cleanName
            )
        }

        val weight = wTrim.toDoubleOrNull()
        val height = hTrim.toDoubleOrNull()
        if (weight == null || height == null || weight !in 25.0..250.0 || height !in 100.0..230.0) {
            return ProfileValidationResult(
                isValid = false,
                errorField = "BMI_OUT_OF_RANGE"
            )
        }

        return ProfileValidationResult(
            isValid = true,
            cleanName = cleanName,
            weightKg = weight,
            heightCm = height,
            calculatedBmi = calculateBmi(weight, height)
        )
    }

    fun bodySpForSize(sizeKey: String): Float = when (sizeKey) {
        SettingsManager.SIZE_SMALL -> 12f
        SettingsManager.SIZE_LARGE -> 17f
        else -> 14f
    }

    fun titleSpForSize(sizeKey: String): Float = when (sizeKey) {
        SettingsManager.SIZE_SMALL -> 18f
        SettingsManager.SIZE_LARGE -> 25f
        else -> 21f
    }
}
