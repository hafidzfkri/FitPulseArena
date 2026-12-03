package com.example.fitpulsearena

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.fitpulsearena.databinding.ActivityActiveWorkoutBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.util.Locale

/**
 * Instrumen Eksekusi Latihan Aktif dengan kontrol beban/repetisi ramah sentuhan,
 * Rest Timer Non-Lingkaran (Typography-Led 92sp + Horizontal Timing Track 6dp),
 * dan efek suara WAV SoundPool (Praktek_4, 5, & 12).
 */
class ActiveWorkoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActiveWorkoutBinding
    private lateinit var program: PresetWorkout

    private lateinit var soundPool: SoundPool
    private val cueSoundIds = mutableMapOf<String, Int>()
    private var loadedCueCount = 0

    private var currentExerciseIndex = 0
    private var completedSets = 0
    private var totalReps = 0
    private var sessionStartMillis = 0L
    private val loggedSetLines = arrayListOf<String>()

    private var restTimer: CountDownTimer? = null
    private var totalRestMillis = 60_000L
    private var remainingRestMillis = 60_000L
    private var remainingRestSeconds = 60
    private var isRestPaused = false

    override fun onCreate(savedInstanceState: Bundle?) {
        SettingsManager.applyAppThemeAndLocale(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityActiveWorkoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.frameActiveWorkout) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val workoutId = intent.getStringExtra(EXTRA_WORKOUT_ID).orEmpty()
        program = PresetWorkoutsData.findById(workoutId) ?: PresetWorkoutsData.programs.first()

        if (savedInstanceState != null) {
            currentExerciseIndex = savedInstanceState.getInt(KEY_EXERCISE_INDEX, 0)
                .coerceIn(0, program.exercises.lastIndex)
            completedSets = savedInstanceState.getInt(KEY_COMPLETED_SETS, 0)
            totalReps = savedInstanceState.getInt(KEY_TOTAL_REPS, 0)
            sessionStartMillis = savedInstanceState.getLong(KEY_START_MILLIS, System.currentTimeMillis())
            binding.etWeightInput.setText(savedInstanceState.getString(KEY_WEIGHT_INPUT, "20"))
            savedInstanceState.getStringArrayList(KEY_LOGGED_LINES)?.let {
                loggedSetLines.clear()
                loggedSetLines.addAll(it)
            }
        } else {
            sessionStartMillis = System.currentTimeMillis()
        }

        setupSoundPoolAndWavCues()
        setupSessionControls()
        renderCurrentExercise(prefillInputs = savedInstanceState == null)
        renderCountersAndLogList()
    }

    private fun setupSoundPoolAndWavCues() {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                loadedCueCount++
                if (loadedCueCount >= NadaGenerator.ALL_CUES.size) {
                    binding.tvAudioCueStatus.text = getString(R.string.active_audio_ready)
                }
            }
        }

        val cueFolder = File(cacheDir, "audio_cues").apply { mkdirs() }
        NadaGenerator.ALL_CUES.forEach { cue ->
            val wavFile = NadaGenerator.simpanWav(cueFolder, cue)
            cueSoundIds[cue.name] = soundPool.load(wavFile.absolutePath, 1)
        }
    }

    private fun playAudioCue(cue: AudioCue) {
        val soundId = cueSoundIds[cue.name] ?: return
        soundPool.play(soundId, 0.85f, 0.85f, 1, 0, 1f)
    }

    private fun setupSessionControls() {
        binding.btnCancelSession.setOnClickListener {
            confirmDiscardSession()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.overlayRestTimer.isVisible) {
                    hideRestOverlay()
                } else {
                    confirmDiscardSession()
                }
            }
        })

        binding.btnPrevExercise.setOnClickListener {
            if (currentExerciseIndex > 0) {
                currentExerciseIndex--
                renderCurrentExercise(prefillInputs = true)
                MotionHelper.slideExerciseTransition(binding.cardCurrentExercise, movingForward = false)
            }
        }

        binding.btnNextExercise.setOnClickListener {
            if (currentExerciseIndex < program.exercises.lastIndex) {
                currentExerciseIndex++
                renderCurrentExercise(prefillInputs = true)
                MotionHelper.slideExerciseTransition(binding.cardCurrentExercise, movingForward = true)
            }
        }

        // Thumb-friendly Weight & Reps Steppers
        binding.btnWeightMinus.setOnClickListener {
            binding.etWeightInput.setText(
                WorkoutSessionCalculator.stepWeightKg(binding.etWeightInput.text?.toString().orEmpty(), -2.5)
            )
        }
        binding.btnWeightPlus.setOnClickListener {
            binding.etWeightInput.setText(
                WorkoutSessionCalculator.stepWeightKg(binding.etWeightInput.text?.toString().orEmpty(), 2.5)
            )
        }
        binding.btnRepsMinus.setOnClickListener {
            binding.etRepsInput.setText(
                WorkoutSessionCalculator.stepReps(binding.etRepsInput.text?.toString().orEmpty(), -1)
            )
        }
        binding.btnRepsPlus.setOnClickListener {
            binding.etRepsInput.setText(
                WorkoutSessionCalculator.stepReps(binding.etRepsInput.text?.toString().orEmpty(), 1)
            )
        }

        binding.btnLogSet.setOnClickListener {
            handleLogSet()
        }

        binding.btnFinishWorkout.setOnClickListener {
            handleFinishWorkout()
        }

        binding.btnPauseResumeRest.setOnClickListener {
            togglePauseResumeRest()
        }

        binding.btnAdd15SecRest.setOnClickListener {
            remainingRestMillis += 15_000L
            totalRestMillis = maxOf(totalRestMillis, remainingRestMillis)
            remainingRestSeconds = ((remainingRestMillis + 999L) / 1_000L).toInt()
            updateRestTimerUi()
            if (!isRestPaused) {
                runRestCountdown(remainingRestMillis)
            }
        }

        binding.btnSkipRest.setOnClickListener {
            hideRestOverlay()
        }
    }

    private fun defaultWeightForEquipment(equipment: String): String {
        val lower = equipment.lowercase(Locale.US)
        return when {
            lower.contains("barbell") -> "40"
            lower.contains("dumbbell") -> "14"
            else -> "0"
        }
    }

    private fun renderCurrentExercise(prefillInputs: Boolean) {
        val exercise = program.exercises[currentExerciseIndex]
        binding.tvActiveWorkoutMeta.text = getString(
            R.string.active_meta_progress_format,
            currentExerciseIndex + 1,
            program.exercises.size
        )
        binding.tvCurrentExerciseStep.text = getString(
            R.string.active_step_badge_format,
            currentExerciseIndex + 1
        )
        binding.tvCurrentExerciseTarget.text = getString(
            R.string.active_target_sets_reps_format,
            exercise.sets,
            exercise.reps
        )
        binding.tvCurrentExerciseName.text = exercise.name.uppercase(Locale.getDefault())
        binding.tvCurrentExerciseInstruction.text = exercise.instruction

        val isUpperPush = exercise.name.contains("Bench", ignoreCase = true) ||
            exercise.name.contains("Push", ignoreCase = true) ||
            exercise.name.contains("Press", ignoreCase = true)
        binding.ivExerciseReference.setImageResource(
            if (isUpperPush) R.drawable.img_ref_bench_press else R.drawable.img_ref_deadlift_grip
        )

        binding.btnPrevExercise.isEnabled = currentExerciseIndex > 0
        binding.btnNextExercise.isEnabled = currentExerciseIndex < program.exercises.lastIndex

        binding.tvNextMovementHint.text = if (currentExerciseIndex < program.exercises.lastIndex) {
            getString(
                R.string.active_next_movement_format,
                program.exercises[currentExerciseIndex + 1].name
            )
        } else {
            getString(R.string.active_next_movement_final)
        }

        if (prefillInputs) {
            binding.etWeightInput.setText(defaultWeightForEquipment(exercise.equipment))
            binding.etRepsInput.setText(exercise.reps.toString())
            binding.etRepsInput.error = null
        }

        binding.btnLogSet.text = getString(R.string.active_btn_log_set_numbered, completedSets + 1)
    }

    private fun handleLogSet() {
        val rawReps = binding.etRepsInput.text?.toString().orEmpty()
        val validReps = WorkoutSessionCalculator.parseValidReps(rawReps)
        if (validReps == null) {
            binding.etRepsInput.error = getString(R.string.error_invalid_reps)
            binding.etRepsInput.requestFocus()
            return
        }
        binding.etRepsInput.error = null

        val rawWeight = binding.etWeightInput.text?.toString().orEmpty()
        val validWeight = WorkoutSessionCalculator.parseValidWeightKg(rawWeight) ?: 0.0
        val weightDisplay = if (validWeight % 1.0 == 0.0) {
            validWeight.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", validWeight)
        }

        val currentExercise = program.exercises[currentExerciseIndex]
        completedSets++
        totalReps += validReps

        val logLine = getString(
            R.string.active_logged_row_format,
            completedSets,
            currentExercise.name,
            weightDisplay,
            validReps
        )
        loggedSetLines.add(0, logLine)

        playAudioCue(NadaGenerator.CUE_SET_DONE)
        renderCountersAndLogList()
        binding.btnLogSet.text = getString(R.string.active_btn_log_set_numbered, completedSets + 1)

        val profilePrefs = ProfilePrefsManager(this)
        if (profilePrefs.isAutoStartRestEnabled()) {
            showAndStartRestOverlay(
                restSeconds = profilePrefs.getDefaultRestSeconds(),
                nextWeightDisplay = weightDisplay,
                nextReps = validReps
            )
        }
    }

    private fun renderCountersAndLogList() {
        binding.tvCompletedSetsCount.text = getString(R.string.active_sets_done_format, completedSets)
        binding.tvTotalRepsCount.text = getString(R.string.active_total_reps_format, totalReps)

        binding.tvEmptyLoggedSets.isVisible = loggedSetLines.isEmpty()
        binding.containerLoggedSets.removeAllViews()

        val ivoryColor = ContextCompat.getColor(this, R.color.fp_text_ivory)
        val ruleColor = ContextCompat.getColor(this, R.color.fp_rule_hairline)
        val density = resources.displayMetrics.density

        loggedSetLines.forEach { entry ->
            val tv = TextView(this).apply {
                text = entry
                setTextColor(ivoryColor)
                textSize = 13f
                fontFeatureSettings = "tnum"
                val padV = (10 * density).toInt()
                setPadding(0, padV, 0, padV)
            }
            val divider = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (1 * density).toInt().coerceAtLeast(1)
                )
                setBackgroundColor(ruleColor)
            }
            binding.containerLoggedSets.addView(tv)
            binding.containerLoggedSets.addView(divider)
        }
    }

    private fun showAndStartRestOverlay(
        restSeconds: Int,
        nextWeightDisplay: String,
        nextReps: Int
    ) {
        isRestPaused = false
        totalRestMillis = restSeconds * 1_000L
        remainingRestMillis = totalRestMillis
        remainingRestSeconds = restSeconds

        val currentExercise = program.exercises[currentExerciseIndex]
        binding.tvRestStatusLabel.text = getString(R.string.rest_status_running)
        binding.btnPauseResumeRest.text = getString(R.string.rest_btn_pause)
        binding.tvRestNextHint.text = getString(
            R.string.rest_up_next_format,
            completedSets + 1,
            currentExercise.name,
            nextWeightDisplay,
            nextReps
        )
        updateRestTimerUi()

        val openDur = MotionHelper.duration(this, 220L)
        binding.overlayRestTimer.animate().cancel()
        binding.overlayRestTimer.isVisible = true
        if (openDur == 0L) {
            binding.overlayRestTimer.alpha = 1f
            binding.overlayRestTimer.scaleX = 1f
            binding.overlayRestTimer.scaleY = 1f
        } else {
            binding.overlayRestTimer.alpha = 0f
            binding.overlayRestTimer.scaleX = 0.98f
            binding.overlayRestTimer.scaleY = 0.98f
            binding.overlayRestTimer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(openDur)
                .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
                .start()
        }

        runRestCountdown(remainingRestMillis)
    }

    private fun updateRestTimerUi() {
        binding.tvRestCountdown.text = WorkoutSessionCalculator.formatCountdown(remainingRestSeconds)
        binding.progressRestTrack.progress = WorkoutSessionCalculator.computeRestTrackProgressPermille(
            remainingMillis = remainingRestMillis,
            totalMillis = totalRestMillis
        )
    }

    private fun runRestCountdown(durationMillis: Long) {
        restTimer?.cancel()
        restTimer = object : CountDownTimer(durationMillis, 50L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingRestMillis = millisUntilFinished
                remainingRestSeconds = ((millisUntilFinished + 999L) / 1_000L).toInt()
                updateRestTimerUi()
            }

            override fun onFinish() {
                remainingRestMillis = 0L
                remainingRestSeconds = 0
                updateRestTimerUi()
                playAudioCue(NadaGenerator.CUE_REST_FINISH)
                hideRestOverlay()
            }
        }.start()
    }

    private fun togglePauseResumeRest() {
        if (!isRestPaused) {
            isRestPaused = true
            restTimer?.cancel()
            binding.tvRestStatusLabel.text = getString(R.string.rest_status_paused)
            binding.btnPauseResumeRest.text = getString(R.string.rest_btn_resume)
        } else {
            isRestPaused = false
            binding.tvRestStatusLabel.text = getString(R.string.rest_status_running)
            binding.btnPauseResumeRest.text = getString(R.string.rest_btn_pause)
            runRestCountdown(remainingRestMillis)
        }
    }

    private fun hideRestOverlay() {
        restTimer?.cancel()
        isRestPaused = false
        binding.overlayRestTimer.isVisible = false
    }

    private fun handleFinishWorkout() {
        if (completedSets < 1) {
            Toast.makeText(
                this,
                getString(R.string.toast_complete_at_least_one_set),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        restTimer?.cancel()
        playAudioCue(NadaGenerator.CUE_WORKOUT_COMPLETE)

        val completedAt = System.currentTimeMillis()
        val durationMinutes = WorkoutSessionCalculator.computeElapsedMinutes(
            startEpochMillis = sessionStartMillis,
            endEpochMillis = completedAt
        )
        val xpEarned = WorkoutSessionCalculator.calculateXpEarned(completedSets)
        val summaryNote = getString(R.string.summary_note_format, completedSets, totalReps)

        val summaryIntent = Intent(this, WorkoutSummaryActivity::class.java).apply {
            putExtra(WorkoutSummaryActivity.EXTRA_WORKOUT_TITLE, program.title)
            putExtra(WorkoutSummaryActivity.EXTRA_WORKOUT_CODE, program.displayCode)
            putExtra(WorkoutSummaryActivity.EXTRA_DURATION_MINUTES, durationMinutes)
            putExtra(WorkoutSummaryActivity.EXTRA_COMPLETED_SETS, completedSets)
            putExtra(WorkoutSummaryActivity.EXTRA_TOTAL_REPS, totalReps)
            putExtra(WorkoutSummaryActivity.EXTRA_XP_EARNED, xpEarned)
            putExtra(WorkoutSummaryActivity.EXTRA_SUMMARY_NOTE, summaryNote)
            putExtra(WorkoutSummaryActivity.EXTRA_COMPLETED_AT, completedAt)
        }
        startActivity(summaryIntent)
        finish()
    }

    private fun confirmDiscardSession() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_cancel_workout_title)
            .setMessage(R.string.dialog_cancel_workout_msg)
            .setPositiveButton(R.string.dialog_btn_confirm_cancel) { _, _ ->
                restTimer?.cancel()
                finish()
            }
            .setNegativeButton(R.string.dialog_btn_keep_training, null)
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_EXERCISE_INDEX, currentExerciseIndex)
        outState.putInt(KEY_COMPLETED_SETS, completedSets)
        outState.putInt(KEY_TOTAL_REPS, totalReps)
        outState.putLong(KEY_START_MILLIS, sessionStartMillis)
        outState.putString(KEY_WEIGHT_INPUT, binding.etWeightInput.text?.toString().orEmpty())
        outState.putStringArrayList(KEY_LOGGED_LINES, loggedSetLines)
    }

    override fun onDestroy() {
        restTimer?.cancel()
        soundPool.release()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_WORKOUT_ID = "extra_workout_id"

        private const val KEY_EXERCISE_INDEX = "key_exercise_index"
        private const val KEY_COMPLETED_SETS = "key_completed_sets"
        private const val KEY_TOTAL_REPS = "key_total_reps"
        private const val KEY_START_MILLIS = "key_start_millis"
        private const val KEY_WEIGHT_INPUT = "key_weight_input"
        private const val KEY_LOGGED_LINES = "key_logged_lines"

        fun createIntent(context: Context, workoutId: String): Intent {
            return Intent(context, ActiveWorkoutActivity::class.java).apply {
                putExtra(EXTRA_WORKOUT_ID, workoutId)
            }
        }
    }
}
