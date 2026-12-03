package com.example.fitpulsearena

/**
 * Representasi satu gerakan di dalam program latihan preset (Praktek_1: data class).
 */
data class WorkoutExerciseItem(
    val name: String,
    val targetMuscle: String,
    val equipment: String,
    val sets: Int,
    val reps: Int,
    val instruction: String
)

/**
 * Representasi satu program latihan preset FitPulse Arena (Final Scope v2).
 */
data class PresetWorkout(
    val id: String,
    val displayCode: String,
    val title: String,
    val categoryTag: String,
    val estimatedMinutes: Int,
    val defaultRestSeconds: Int,
    val summary: String,
    val exercises: List<WorkoutExerciseItem>
) {
    fun totalSets(): Int = exercises.sumOf { it.sets }

    fun exercisePreviewLine(): String =
        exercises.take(3).joinToString(", ") { it.name }
}

/**
 * Sumber data statis untuk 3 Preset Workout Programs (Praktek_1: Collections & Functions).
 */
object PresetWorkoutsData {

    val programs: List<PresetWorkout> = listOf(
        PresetWorkout(
            id = "upper_body",
            displayCode = "UPPER BODY",
            title = "Upper Body Foundation",
            categoryTag = "Kekuatan",
            estimatedMinutes = 40,
            defaultRestSeconds = 60,
            summary = "Fokus pada kekuatan dorong dan tarik tubuh bagian atas.",
            exercises = listOf(
                WorkoutExerciseItem(
                    name = "Barbell Bench Press",
                    targetMuscle = "Dada & Triceps",
                    equipment = "Barbell",
                    sets = 3,
                    reps = 10,
                    instruction = "Turunkan bar perlahan ke dada tengah, dorong lurus dan stabil ke atas."
                ),
                WorkoutExerciseItem(
                    name = "Incline Push-Ups",
                    targetMuscle = "Dada & Bahu Depan",
                    equipment = "Bodyweight",
                    sets = 3,
                    reps = 12,
                    instruction = "Jaga tubuh tetap lurus dari bahu hingga tumit, siku membentuk sudut 45 derajat."
                ),
                WorkoutExerciseItem(
                    name = "Dumbbell Bent-Over Row",
                    targetMuscle = "Punggung Atas & Biceps",
                    equipment = "Dumbbell",
                    sets = 3,
                    reps = 10,
                    instruction = "Tarik beban ke arah pinggul dengan punggung rata dan bahu terkunci."
                ),
                WorkoutExerciseItem(
                    name = "Dumbbell Overhead Press",
                    targetMuscle = "Bahu & Inti",
                    equipment = "Dumbbell",
                    sets = 3,
                    reps = 10,
                    instruction = "Dorong dumbbell vertikal di atas kepala tanpa melengkungkan punggung bawah."
                )
            )
        ),
        PresetWorkout(
            id = "lower_core",
            displayCode = "LOWER BODY & CORE",
            title = "Lower Body & Core Strength",
            categoryTag = "Fondasi",
            estimatedMinutes = 45,
            defaultRestSeconds = 60,
            summary = "Membangun kekuatan paha, glutes, dan stabilitas otot inti.",
            exercises = listOf(
                WorkoutExerciseItem(
                    name = "Barbell Back Squat",
                    targetMuscle = "Paha Depan & Glutes",
                    equipment = "Barbell",
                    sets = 4,
                    reps = 8,
                    instruction = "Turunkan pinggul hingga sejajar lutut dengan dada tegak dan tumit menapak penuh."
                ),
                WorkoutExerciseItem(
                    name = "Dumbbell Walking Lunges",
                    targetMuscle = "Paha & Keseimbangan",
                    equipment = "Dumbbell",
                    sets = 3,
                    reps = 10,
                    instruction = "Melangkah stabil ke depan dan turunkan lutut belakang mendekati lantai."
                ),
                WorkoutExerciseItem(
                    name = "Romanian Deadlift",
                    targetMuscle = "Hamstring & Glutes",
                    equipment = "Barbell",
                    sets = 3,
                    reps = 10,
                    instruction = "Dorong pinggul ke belakang dengan lutut sedikit ditekuk hingga hamstring terasa meregang."
                ),
                WorkoutExerciseItem(
                    name = "Plank Hold",
                    targetMuscle = "Otot Inti (Core)",
                    equipment = "Bodyweight",
                    sets = 3,
                    reps = 45,
                    instruction = "Tahan posisi lurus bertumpu pada lengan bawah selama target hitungan detik."
                )
            )
        ),
        PresetWorkout(
            id = "full_body",
            displayCode = "FULL BODY CONDITIONING",
            title = "Full Body Arena Conditioning",
            categoryTag = "Daya tahan",
            estimatedMinutes = 30,
            defaultRestSeconds = 45,
            summary = "Sesi metabolik seluruh tubuh dengan jeda istirahat singkat dan terukur.",
            exercises = listOf(
                WorkoutExerciseItem(
                    name = "Goblet Squat",
                    targetMuscle = "Paha & Inti",
                    equipment = "Dumbbell",
                    sets = 3,
                    reps = 12,
                    instruction = "Pegang beban di depan dada, turun terkontrol dan dorong kuat dari tumit."
                ),
                WorkoutExerciseItem(
                    name = "Push-Ups",
                    targetMuscle = "Dada & Lengan",
                    equipment = "Bodyweight",
                    sets = 3,
                    reps = 12,
                    instruction = "Kencangkan perut dan turunkan dada mendekati lantai secara penuh."
                ),
                WorkoutExerciseItem(
                    name = "Mountain Climbers",
                    targetMuscle = "Kardio & Inti",
                    equipment = "Bodyweight",
                    sets = 3,
                    reps = 20,
                    instruction = "Tarik lutut bergantian ke arah dada dengan tempo stabil dari posisi plank tinggi."
                ),
                WorkoutExerciseItem(
                    name = "Dumbbell Thruster",
                    targetMuscle = "Seluruh Tubuh",
                    equipment = "Dumbbell",
                    sets = 3,
                    reps = 10,
                    instruction = "Gabungkan gerakan squat dengan dorongan beban ke atas kepala dalam satu alur."
                )
            )
        )
    )

    fun findById(id: String): PresetWorkout? =
        programs.firstOrNull { it.id == id }
}
