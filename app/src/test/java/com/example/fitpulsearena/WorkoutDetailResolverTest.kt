package com.example.fitpulsearena

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutDetailResolverTest {

    @Test
    fun `resolvePreset builds complete detail model with sequential 1-based step numbers`() {
        val model = WorkoutDetailResolver.resolvePreset("lower_core")

        assertEquals("lower_core", model.workoutId)
        assertEquals("LOWER BODY & CORE", model.displayHeading)
        assertEquals("Lower Body & Core Strength", model.subtitle)
        assertTrue(model.metaLine.contains("45"))
        assertTrue(model.metaLine.contains("60"))
        assertTrue(model.canStartSession)
        assertEquals(4, model.steps.size)
        assertEquals(1, model.steps[0].stepNumber)
        assertEquals(4, model.steps[3].stepNumber)
        assertEquals("4 × 8", model.steps[0].setsRepsBadge)
    }

    @Test
    fun `resolvePreset falls back to first preset workout when workoutId is unknown or blank`() {
        val fallback = WorkoutDetailResolver.resolvePreset("")

        assertEquals("upper_body", fallback.workoutId)
        assertEquals("UPPER BODY", fallback.displayHeading)
        assertTrue(fallback.steps.isNotEmpty())
    }

    @Test
    fun `resolveSingleExercise builds read-only exercise detail model without session start button`() {
        val model = WorkoutDetailResolver.resolveSingleExercise(
            name = "Barbell Bench Press",
            muscleAndEquipment = "Dada & Triceps · Barbell",
            sets = 3,
            reps = 10,
            instruction = "Turunkan bar perlahan ke dada tengah."
        )

        assertEquals("", model.workoutId)
        assertEquals("Barbell Bench Press", model.displayHeading)
        assertFalse(model.canStartSession)
        assertEquals(1, model.steps.size)
        assertEquals("3 × 10", model.steps.first().setsRepsBadge)
    }
}
