package com.example.fitpulsearena

import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.fitpulsearena.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

/**
 * Tab 1 — Beranda FitPulse Arena (C - Hybrid):
 * Header sapaan + chip level, kartu hero gelap 24dp dengan foto + scrim tonal,
 * kartu ring progres mingguan 20dp, dan tiga kartu statistik sejajar.
 */
class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var latestWeeklySessionsCount = 0
    private var hasAnimatedInitialMetrics = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)
        val dao = FitPulseDatabase.getInstance(requireContext()).fitPulseDao()

        if (savedInstanceState == null) {
            MotionHelper.revealStaggered(
                listOf(
                    binding.homeHeaderBlock,
                    binding.heroPosterBlock,
                    binding.cardWeeklyProgress,
                    binding.rowHomeStats
                )
            )
        }

        val featured = PresetWorkoutsData.programs.first()
        binding.tvHeroTitle.text = featured.displayCode
        binding.tvHeroMeta.text = getString(
            R.string.home_hero_meta_format,
            featured.estimatedMinutes,
            featured.exercises.size
        )

        binding.btnHeroStart.setOnClickListener {
            startActivity(ActiveWorkoutActivity.createIntent(requireContext(), featured.id))
        }

        binding.zoneHeroDetails.setOnClickListener {
            openWorkoutDetail(featured.id)
        }

        val dayTicks: List<View> = listOf(
            binding.tickDayMon,
            binding.tickDayTue,
            binding.tickDayWed,
            binding.tickDayThu,
            binding.tickDayFri,
            binding.tickDaySat,
            binding.tickDaySun
        )
        val dayLabels: List<TextView> = listOf(
            binding.tvDayMon,
            binding.tvDayTue,
            binding.tvDayWed,
            binding.tvDayThu,
            binding.tvDayFri,
            binding.tvDaySat,
            binding.tvDaySun
        )
        val challengeSegments: List<View> = listOf(
            binding.segChallenge1,
            binding.segChallenge2,
            binding.segChallenge3
        )

        viewLifecycleOwner.lifecycleScope.launch {
            dao.observeAllSessions().collect { sessions ->
                val ctx = requireContext()
                val snapshot = ProgressionHelper.evaluate(sessions)
                latestWeeklySessionsCount = snapshot.currentWeekSessionCount
                val weeklyGoal = ProfilePrefsManager(ctx).getWeeklyGoal().coerceAtLeast(1)

                // 1. Level Chip & Weekly Ring + Count-Up on Initial Load
                val shouldAnimateNumbers = !hasAnimatedInitialMetrics && savedInstanceState == null
                hasAnimatedInitialMetrics = true

                val levelFormat = ctx.getString(R.string.home_level_meta_format)
                val levelNum = snapshot.currentLevel
                if (shouldAnimateNumbers) {
                    MotionHelper.animateCountUp(binding.tvLevelMeta, snapshot.totalXp) { valXp ->
                        String.format(levelFormat, levelNum, valXp)
                    }
                } else {
                    binding.tvLevelMeta.text = String.format(levelFormat, levelNum, snapshot.totalXp)
                }

                // 2. Weekly Ring + Headline + 7-Day Strip
                updateWeeklySummaryUi(
                    completedThisWeek = snapshot.currentWeekSessionCount,
                    weeklyGoal = weeklyGoal,
                    animateRing = shouldAnimateNumbers
                )

                val primaryInk = ContextCompat.getColor(ctx, R.color.fp_text_ivory)
                val mutedInk = ContextCompat.getColor(ctx, R.color.fp_text_muted)

                dayTicks.forEachIndexed { index, tickView ->
                    val isTrained = snapshot.activeDayFlagsMondayFirst.getOrElse(index) { false }
                    tickView.setBackgroundResource(
                        if (isTrained) R.drawable.bg_day_tick_active else R.drawable.bg_day_tick_inactive
                    )
                    dayLabels[index].apply {
                        setTextColor(if (isTrained) primaryInk else mutedInk)
                        setTypeface(null, if (isTrained) Typeface.BOLD else Typeface.NORMAL)
                    }
                }

                // 3. Challenge Segments
                challengeSegments.forEachIndexed { index, segView ->
                    val filled = index < snapshot.weeklyChallengeProgress
                    segView.setBackgroundResource(
                        if (filled) R.drawable.bg_day_tick_active else R.drawable.bg_day_tick_inactive
                    )
                }

                if (snapshot.isWeeklyChallengeCompleted) {
                    binding.tvChallengeRewardBadge.text =
                        getString(R.string.home_weekly_challenge_completed_badge)
                    binding.tvChallengeRewardBadge.setTextColor(primaryInk)
                } else {
                    binding.tvChallengeRewardBadge.text =
                        getString(R.string.home_weekly_challenge_reward)
                    binding.tvChallengeRewardBadge.setTextColor(mutedInk)
                }

                // 4. Three Side-by-Side Stat Cards (400ms Count-Up via MotionHelper)
                if (shouldAnimateNumbers) {
                    MotionHelper.animateCountUp(binding.tvHomeStatSessions, snapshot.totalCompletedWorkouts)
                    MotionHelper.animateCountUp(binding.tvHomeStatMinutes, snapshot.totalDurationMinutes)
                    MotionHelper.animateCountUp(binding.tvHomeStatXp, snapshot.totalXp)
                } else {
                    binding.tvHomeStatSessions.text = snapshot.totalCompletedWorkouts.toString()
                    binding.tvHomeStatMinutes.text = snapshot.totalDurationMinutes.toString()
                    binding.tvHomeStatXp.text = snapshot.totalXp.toString()
                }
            }
        }
    }

    private fun updateWeeklySummaryUi(
        completedThisWeek: Int,
        weeklyGoal: Int,
        animateRing: Boolean = false
    ) {
        val safeGoal = weeklyGoal.coerceAtLeast(1)
        binding.tvWeeklyRatio.text = getString(
            R.string.home_weekly_ratio_format,
            completedThisWeek,
            safeGoal
        )
        binding.tvWeeklyCount.text = getString(
            R.string.home_weekly_sessions_format,
            completedThisWeek,
            safeGoal
        )
        val remaining = (safeGoal - completedThisWeek).coerceAtLeast(0)
        binding.tvChallengeHeadline.text = if (remaining == 0) {
            getString(R.string.home_weekly_goal_reached_title)
        } else {
            getString(R.string.home_weekly_remaining_title_format, remaining)
        }
        val ringPermille = ((completedThisWeek.toFloat() / safeGoal.toFloat()) * 1000f)
            .toInt()
            .coerceIn(0, 1000)
        if (animateRing) {
            MotionHelper.animateProgress(binding.ringWeeklyProgress, ringPermille)
        } else {
            binding.ringWeeklyProgress.progress = ringPermille
        }
    }

    override fun onResume() {
        super.onResume()
        val ctx = requireContext()
        val profilePrefs = ProfilePrefsManager(ctx)
        val settings = SettingsManager(ctx)
        val goal = profilePrefs.getWeeklyGoal().coerceAtLeast(1)

        binding.tvGreeting.text = getString(
            R.string.greeting_named_format,
            profilePrefs.getName()
        )
        binding.tvGreeting.setTextSize(TypedValue.COMPLEX_UNIT_SP, settings.bodyTextSizeSp())
        updateWeeklySummaryUi(latestWeeklySessionsCount, goal)
    }

    private fun openWorkoutDetail(workoutId: String) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, WorkoutDetailFragment.newInstance(workoutId))
            .addToBackStack("detail")
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
