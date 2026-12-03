package com.example.fitpulsearena

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetWorkoutsDataTest {

    @Test
    fun `provides exactly three curated preset workout programs`() {
        val programs = PresetWorkoutsData.programs
        assertEquals(3, programs.size)
    }

    @Test
    fun `each preset workout has valid duration rest seconds and non-empty exercise sequence`() {
        PresetWorkoutsData.programs.forEach { workout ->
            assertTrue("Title must not be blank", workout.title.isNotBlank())
            assertTrue("Category tag must not be blank", workout.categoryTag.isNotBlank())
            assertTrue("Estimated minutes must be positive", workout.estimatedMinutes >= 15)
            assertTrue("Default rest seconds must be at least 30s", workout.defaultRestSeconds >= 30)
            assertTrue("Must contain at least 4 exercises", workout.exercises.size >= 4)
            workout.exercises.forEach { item ->
                assertTrue(item.name.isNotBlank())
                assertTrue(item.sets >= 2)
                assertTrue(item.reps >= 6)
                assertTrue(item.instruction.isNotBlank())
            }
        }
    }

    @Test
    fun `findById returns matching preset workout or null for unknown id`() {
        val upperBody = PresetWorkoutsData.findById("upper_body")
        assertNotNull(upperBody)
        assertEquals("UPPER BODY", upperBody?.displayCode)

        val unknown = PresetWorkoutsData.findById("non_existent_program")
        assertNull(unknown)
    }

    @Test
    fun `totalSets calculates exact sum of sets across all exercises in workout`() {
        val upperBody = PresetWorkoutsData.findById("upper_body")!!
        val expectedSets = upperBody.exercises.sumOf { it.sets }
        assertEquals(expectedSets, upperBody.totalSets())
        assertTrue(upperBody.totalSets() >= 12)
    }
}
