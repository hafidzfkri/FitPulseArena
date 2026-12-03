package com.example.fitpulsearena

/**
 * Model UI untuk satu langkah gerakan di layar WorkoutDetailFragment.
 */
data class WorkoutStepUiModel(
    val stepNumber: Int,
    val name: String,
    val muscleAndEquipment: String,
    val setsRepsBadge: String,
    val instruction: String
)

/**
 * Model UI terpadu untuk rincian program latihan maupun rincian satu gerakan.
 */
data class WorkoutDetailUiModel(
    val workoutId: String,
    val displayHeading: String,
    val subtitle: String,
    val metaLine: String,
    val summary: String,
    val canStartSession: Boolean,
    val steps: List<WorkoutStepUiModel>
)

/**
 * Resolver murni (pure Kotlin) untuk menerjemahkan argumen Bundle WorkoutDetailFragment
 * menjadi model tampilan yang teruji dengan JUnit (Praktek_1 & Praktek_10).
 */
object WorkoutDetailResolver {

    fun resolvePreset(workoutId: String): WorkoutDetailUiModel {
        val program = PresetWorkoutsData.findById(workoutId)
            ?: PresetWorkoutsData.programs.first()

        val steps = program.exercises.mapIndexed { index, exercise ->
            WorkoutStepUiModel(
                stepNumber = index + 1,
                name = exercise.name,
                muscleAndEquipment = "${exercise.targetMuscle} · ${exercise.equipment}",
                setsRepsBadge = "${exercise.sets} × ${exercise.reps}",
                instruction = exercise.instruction
            )
        }

        return WorkoutDetailUiModel(
            workoutId = program.id,
            displayHeading = program.displayCode,
            subtitle = program.title,
            metaLine = "${program.categoryTag} · ${program.estimatedMinutes} mnt · ${program.totalSets()} set · Istirahat ${program.defaultRestSeconds}d",
            summary = program.summary,
            canStartSession = true,
            steps = steps
        )
    }

    fun resolveSingleExercise(
        name: String,
        muscleAndEquipment: String,
        sets: Int,
        reps: Int,
        instruction: String
    ): WorkoutDetailUiModel {
        return WorkoutDetailUiModel(
            workoutId = "",
            displayHeading = name,
            subtitle = muscleAndEquipment,
            metaLine = "Teknik gerakan · $sets set × $reps repetisi",
            summary = instruction,
            canStartSession = false,
            steps = listOf(
                WorkoutStepUiModel(
                    stepNumber = 1,
                    name = name,
                    muscleAndEquipment = muscleAndEquipment,
                    setsRepsBadge = "$sets × $reps",
                    instruction = instruction
                )
            )
        )
    }
}
