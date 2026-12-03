package com.example.fitpulsearena

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseLibraryHelperTest {

    @Test
    fun `seedExercises provides exactly 10 curated movements with valid fields`() {
        val seeds = ExerciseLibraryHelper.seedExercises()

        assertEquals(10, seeds.size)
        assertEquals(10, seeds.map { it.name }.distinct().size)
        seeds.forEach { entity ->
            assertEquals(0, entity.id)
            assertTrue(entity.name.isNotBlank())
            assertTrue(entity.category.isNotBlank())
            assertTrue(entity.targetMuscle.isNotBlank())
            assertTrue(entity.equipment.isNotBlank())
            assertTrue(entity.defaultSets >= 1)
            assertTrue(entity.defaultReps >= 1)
            assertTrue(entity.instructions.isNotBlank())
        }
    }

    @Test
    fun `formatLikeQuery trims whitespace and wraps keyword with SQLite percent wildcards`() {
        assertEquals("%bench%", ExerciseLibraryHelper.formatLikeQuery("  bench  "))
        assertEquals("%%", ExerciseLibraryHelper.formatLikeQuery("   "))
    }

    @Test
    fun `buildNewExercise rejects blank name or targetMuscle and creates clean entity when valid`() {
        val invalidName = ExerciseLibraryHelper.buildNewExercise(
            name = "   ",
            targetMuscle = "Bahu",
            equipment = "Dumbbell",
            setsInput = "3",
            repsInput = "12",
            instructions = ""
        )
        assertNull(invalidName)

        val invalidMuscle = ExerciseLibraryHelper.buildNewExercise(
            name = "Lateral Raise",
            targetMuscle = "",
            equipment = "Dumbbell",
            setsInput = "3",
            repsInput = "12",
            instructions = ""
        )
        assertNull(invalidMuscle)

        val valid = ExerciseLibraryHelper.buildNewExercise(
            name = "  Dumbbell Lateral Raise  ",
            targetMuscle = "  Bahu Samping  ",
            equipment = "",
            setsInput = "4",
            repsInput = "15",
            instructions = ""
        )
        assertNotNull(valid)
        assertEquals("Dumbbell Lateral Raise", valid!!.name)
        assertEquals("Bahu Samping", valid.targetMuscle)
        assertEquals("Bodyweight", valid.equipment)
        assertEquals(4, valid.defaultSets)
        assertEquals(15, valid.defaultReps)
        assertTrue(valid.instructions.isNotBlank())
    }
}
