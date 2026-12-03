package com.example.fitpulsearena

import android.animation.ValueAnimator
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.fitpulsearena.databinding.ActivityWorkoutSummaryBinding
import kotlinx.coroutines.launch

/**
 * Layar ringkasan sesi selesai berbasis matriks terbuka 2x2 bersekat garis 1dp,
 * dilengkapi hitung naik angka XP tabular terkendali (380ms, tanpa konfeti)
 * dan ekspor ACTION_SEND (Praktek_4 & Praktek_13).
 */
class WorkoutSummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkoutSummaryBinding
    private var isSessionSaved = false
    private var xpAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        SettingsManager.applyAppThemeAndLocale(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityWorkoutSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.summaryRoot) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val workoutTitle = intent.getStringExtra(EXTRA_WORKOUT_TITLE).orEmpty()
        val workoutCode = intent.getStringExtra(EXTRA_WORKOUT_CODE).orEmpty()
        val durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 1)
        val completedSets = intent.getIntExtra(EXTRA_COMPLETED_SETS, 0)
        val totalReps = intent.getIntExtra(EXTRA_TOTAL_REPS, 0)
        val xpEarned = intent.getIntExtra(EXTRA_XP_EARNED, 0)
        val summaryNote = intent.getStringExtra(EXTRA_SUMMARY_NOTE).orEmpty()
        val completedAt = intent.getLongExtra(EXTRA_COMPLETED_AT, System.currentTimeMillis())

        isSessionSaved = savedInstanceState?.getBoolean(KEY_SESSION_SAVED, false) ?: false

        if (!isSessionSaved && completedSets >= 1 && workoutTitle.isNotBlank()) {
            isSessionSaved = true
            val dao = FitPulseDatabase.getInstance(this).fitPulseDao()
            val entity = WorkoutSessionEntity(
                workoutTitle = workoutTitle,
                durationMinutes = durationMinutes,
                completedSets = completedSets,
                totalReps = totalReps,
                xpEarned = xpEarned,
                summaryNote = summaryNote,
                dateKey = WorkoutSessionCalculator.formatDateKey(completedAt),
                completedAt = completedAt
            )
            lifecycleScope.launch {
                dao.insertSession(entity)
            }
        }

        binding.tvSummaryWorkoutCode.text = workoutCode.ifBlank { workoutTitle.uppercase() }
        binding.tvSummaryWorkoutTitle.text = workoutTitle
        binding.tvSummaryTimestamp.text = WorkoutSessionCalculator.formatDisplayDate(completedAt)
        binding.tvSummaryDuration.text = getString(R.string.summary_stat_duration_value, durationMinutes)
        binding.tvSummarySets.text = completedSets.toString()
        binding.tvSummaryReps.text = totalReps.toString()

        if (savedInstanceState == null) {
            MotionHelper.revealEntrance(binding.summaryContentBlock, baseDurationMs = 280L, translateDp = 8f)
            animateXpEarned(xpEarned)
        } else {
            binding.tvSummaryXp.text = getString(R.string.summary_stat_xp_value, xpEarned)
        }

        binding.btnShareSummary.setOnClickListener {
            val shareText = WorkoutSessionCalculator.buildShareText(
                workoutTitle = workoutTitle,
                durationMinutes = durationMinutes,
                completedSets = completedSets,
                totalReps = totalReps,
                xpEarned = xpEarned
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            try {
                startActivity(
                    Intent.createChooser(
                        sendIntent,
                        getString(R.string.summary_share_chooser_title)
                    )
                )
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    this,
                    getString(R.string.toast_no_share_app),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.btnDoneSummary.setOnClickListener {
            finish()
        }
    }

    private fun animateXpEarned(targetXp: Int) {
        val dur = MotionHelper.duration(this, 380L)
        if (dur == 0L || targetXp <= 0) {
            binding.tvSummaryXp.text = getString(R.string.summary_stat_xp_value, targetXp)
            return
        }
        xpAnimator = ValueAnimator.ofInt(0, targetXp).apply {
            duration = dur
            interpolator = MotionHelper.EASE_OUT_ATHLETIC
            addUpdateListener { anim ->
                val value = anim.animatedValue as Int
                binding.tvSummaryXp.text = getString(R.string.summary_stat_xp_value, value)
            }
            start()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_SESSION_SAVED, isSessionSaved)
    }

    override fun onDestroy() {
        xpAnimator?.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_WORKOUT_TITLE = "extra_workout_title"
        const val EXTRA_WORKOUT_CODE = "extra_workout_code"
        const val EXTRA_DURATION_MINUTES = "extra_duration_minutes"
        const val EXTRA_COMPLETED_SETS = "extra_completed_sets"
        const val EXTRA_TOTAL_REPS = "extra_total_reps"
        const val EXTRA_XP_EARNED = "extra_xp_earned"
        const val EXTRA_SUMMARY_NOTE = "extra_summary_note"
        const val EXTRA_COMPLETED_AT = "extra_completed_at"

        private const val KEY_SESSION_SAVED = "key_session_saved"
    }
}
