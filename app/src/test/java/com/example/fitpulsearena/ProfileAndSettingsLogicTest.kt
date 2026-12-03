package com.example.fitpulsearena

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileAndSettingsLogicTest {

    @Test
    fun `calculateBmi computes accurate 1-decimal BMI and classifies category`() {
        assertNull(ProfileValidator.calculateBmi(weightKg = 0.0, heightCm = 170.0))
        assertNull(ProfileValidator.calculateBmi(weightKg = 70.0, heightCm = 0.0))

        // 70 kg / (1.75 m)^2 = 22.857... -> 22.9 (NORMAL)
        val bmi = ProfileValidator.calculateBmi(weightKg = 70.0, heightCm = 175.0)
        assertEquals(22.9, bmi!!, 0.01)
        assertEquals("NORMAL", ProfileValidator.bmiCategoryCode(bmi))
        assertEquals("UNDERWEIGHT", ProfileValidator.bmiCategoryCode(17.4))
        assertEquals("OVERWEIGHT", ProfileValidator.bmiCategoryCode(26.5))
        assertEquals("OBESE", ProfileValidator.bmiCategoryCode(31.2))
    }

    @Test
    fun `spinnerIndex and restSeconds map bi-directionally for 30s 60s and 90s`() {
        assertEquals(30, ProfileValidator.restSecondsForSpinnerIndex(0))
        assertEquals(60, ProfileValidator.restSecondsForSpinnerIndex(1))
        assertEquals(90, ProfileValidator.restSecondsForSpinnerIndex(2))

        assertEquals(0, ProfileValidator.spinnerIndexForRestSeconds(30))
        assertEquals(1, ProfileValidator.spinnerIndexForRestSeconds(60))
        assertEquals(2, ProfileValidator.spinnerIndexForRestSeconds(90))
    }

    @Test
    fun `validateProfileInputs rejects blank name or unrealistic body metrics and accepts valid inputs`() {
        val blankName = ProfileValidator.validateProfileInputs("", "70", "175")
        assertFalse(blankName.isValid)
        assertEquals("NAME_REQUIRED", blankName.errorField)

        val badMetrics = ProfileValidator.validateProfileInputs("Raka", "500", "80")
        assertFalse(badMetrics.isValid)
        assertEquals("BMI_OUT_OF_RANGE", badMetrics.errorField)

        val valid = ProfileValidator.validateProfileInputs("  Raka Pratama  ", "68", "172")
        assertTrue(valid.isValid)
        assertEquals("Raka Pratama", valid.cleanName)
        assertEquals(23.0, valid.calculatedBmi!!, 0.01)
    }

    @Test
    fun `text size scale maps small medium and large to distinct sp values`() {
        assertEquals(12f, ProfileValidator.bodySpForSize(SettingsManager.SIZE_SMALL), 0.01f)
        assertEquals(14f, ProfileValidator.bodySpForSize(SettingsManager.SIZE_MEDIUM), 0.01f)
        assertEquals(17f, ProfileValidator.bodySpForSize(SettingsManager.SIZE_LARGE), 0.01f)
    }
}
