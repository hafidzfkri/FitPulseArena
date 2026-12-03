package com.example.fitpulsearena

/**
 * Helper murni untuk 10 data awal gerakan (seed), pola pencarian SQLite LIKE,
 * serta validasi input penambahan gerakan baru (Praktek_1 & Praktek_13).
 */
object ExerciseLibraryHelper {

    const val FILTER_ALL = "ALL"
    const val FILTER_UPPER = "UPPER"
    const val FILTER_LOWER = "LOWER"
    const val FILTER_CORE = "CORE"

    fun seedExercises(): List<ExerciseEntity> = listOf(
        ExerciseEntity(
            name = "Barbell Bench Press",
            category = "Upper Body",
            targetMuscle = "Dada & Triceps",
            equipment = "Barbell",
            difficulty = "Intermediate",
            defaultSets = 3,
            defaultReps = 10,
            instructions = "Turunkan bar perlahan ke dada tengah dengan belikat rapat, lalu dorong lurus ke atas."
        ),
        ExerciseEntity(
            name = "Push-Ups",
            category = "Upper Body",
            targetMuscle = "Dada & Bahu Depan",
            equipment = "Bodyweight",
            difficulty = "Beginner",
            defaultSets = 3,
            defaultReps = 12,
            instructions = "Jaga garis tubuh lurus dari bahu hingga tumit, turunkan dada mendekati lantai dengan siku 45 derajat."
        ),
        ExerciseEntity(
            name = "Dumbbell Bent-Over Row",
            category = "Upper Body",
            targetMuscle = "Punggung Atas & Biceps",
            equipment = "Dumbbell",
            difficulty = "Intermediate",
            defaultSets = 3,
            defaultReps = 10,
            instructions = "Condongkan badan dengan punggung rata, tarik dumbbell ke arah pinggul sambil merapatkan belikat."
        ),
        ExerciseEntity(
            name = "Dumbbell Overhead Press",
            category = "Upper Body",
            targetMuscle = "Bahu & Inti",
            equipment = "Dumbbell",
            difficulty = "Intermediate",
            defaultSets = 3,
            defaultReps = 10,
            instructions = "Dorong dumbbell vertikal di atas kepala dengan otot perut aktif agar punggung bawah tidak melengkung."
        ),
        ExerciseEntity(
            name = "Barbell Back Squat",
            category = "Lower Body",
            targetMuscle = "Paha Depan & Glutes",
            equipment = "Barbell",
            difficulty = "Intermediate",
            defaultSets = 4,
            defaultReps = 8,
            instructions = "Turunkan pinggul hingga sejajar lutut dengan dada tegak dan seluruh telapak kaki menapak stabil."
        ),
        ExerciseEntity(
            name = "Dumbbell Walking Lunges",
            category = "Lower Body",
            targetMuscle = "Paha & Keseimbangan",
            equipment = "Dumbbell",
            difficulty = "Beginner",
            defaultSets = 3,
            defaultReps = 10,
            instructions = "Melangkah terkontrol ke depan, tekuk kedua lutut mendekati 90 derajat, lalu dorong ke langkah berikutnya."
        ),
        ExerciseEntity(
            name = "Romanian Deadlift",
            category = "Lower Body",
            targetMuscle = "Hamstring & Glutes",
            equipment = "Barbell",
            difficulty = "Intermediate",
            defaultSets = 3,
            defaultReps = 10,
            instructions = "Dorong pinggul ke belakang dengan lutut sedikit ditekuk hingga hamstring meregang, lalu kembali tegak."
        ),
        ExerciseEntity(
            name = "Plank Hold",
            category = "Core",
            targetMuscle = "Otot Inti (Core)",
            equipment = "Bodyweight",
            difficulty = "Beginner",
            defaultSets = 3,
            defaultReps = 45,
            instructions = "Tahan posisi lurus bertumpu pada lengan bawah dan ujung kaki sambil mengencangkan perut serta glutes."
        ),
        ExerciseEntity(
            name = "Goblet Squat",
            category = "Conditioning",
            targetMuscle = "Paha & Inti",
            equipment = "Dumbbell",
            difficulty = "Beginner",
            defaultSets = 3,
            defaultReps = 12,
            instructions = "Pegang satu dumbbell di depan dada, turun dalam dengan siku di sisi dalam lutut, lalu dorong kuat."
        ),
        ExerciseEntity(
            name = "Mountain Climbers",
            category = "Conditioning",
            targetMuscle = "Kardio & Inti",
            equipment = "Bodyweight",
            difficulty = "Beginner",
            defaultSets = 3,
            defaultReps = 20,
            instructions = "Dari posisi plank tinggi, tarik lutut bergantian ke arah dada dengan tempo stabil tanpa mengangkat pinggul."
        )
    )

    fun formatLikeQuery(rawInput: String): String = "%${rawInput.trim()}%"

    fun filterExercisesByFocus(
        exercises: List<ExerciseEntity>,
        focusFilter: String,
        searchQuery: String
    ): List<ExerciseEntity> {
        val keyword = searchQuery.trim().lowercase()
        return exercises.filter { item ->
            val matchesFocus = when (focusFilter) {
                FILTER_UPPER -> item.category.equals("Upper Body", ignoreCase = true)
                FILTER_LOWER -> item.category.equals("Lower Body", ignoreCase = true)
                FILTER_CORE -> item.category.equals("Core", ignoreCase = true) ||
                    item.category.equals("Conditioning", ignoreCase = true)
                else -> true
            }
            val matchesKeyword = keyword.isEmpty() ||
                item.name.lowercase().contains(keyword) ||
                item.targetMuscle.lowercase().contains(keyword) ||
                item.equipment.lowercase().contains(keyword)
            matchesFocus && matchesKeyword
        }
    }

    /**
     * Menentukan kunci gambar referensi dokumenter secara selektif hanya pada gerakan compound utama,
     * sehingga katalog menjaga ritme bergantian antara baris bercitra dan baris tipografis bersih.
     */
    fun compoundThumbnailKey(exerciseName: String): String? {
        val lower = exerciseName.trim().lowercase()
        return when {
            lower.contains("bench press") -> "bench"
            lower.contains("back squat") -> "squat"
            lower.contains("deadlift") -> "deadlift"
            else -> null
        }
    }

    fun buildNewExercise(
        name: String,
        targetMuscle: String,
        equipment: String,
        setsInput: String,
        repsInput: String,
        instructions: String
    ): ExerciseEntity? {
        val cleanName = name.trim()
        val cleanMuscle = targetMuscle.trim()
        if (cleanName.isEmpty() || cleanMuscle.isEmpty()) {
            return null
        }

        val cleanEquipment = equipment.trim().ifEmpty { "Bodyweight" }
        val cleanSets = (setsInput.trim().toIntOrNull() ?: 3).coerceAtLeast(1)
        val cleanReps = (repsInput.trim().toIntOrNull() ?: 10).coerceAtLeast(1)
        val cleanInstructions = instructions.trim().ifEmpty {
            "Lakukan gerakan dengan kontrol penuh, punggung netral, dan napas teratur."
        }

        return ExerciseEntity(
            name = cleanName,
            category = "Custom",
            targetMuscle = cleanMuscle,
            equipment = cleanEquipment,
            difficulty = "Intermediate",
            defaultSets = cleanSets,
            defaultReps = cleanReps,
            instructions = cleanInstructions
        )
    }

    suspend fun ensureSeeded(dao: FitPulseDao) {
        if (dao.countExercises() == 0) {
            dao.insertAllExercises(seedExercises())
        }
    }
}
