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
 * Tab 1 — Beranda FitPulse Arena (Komposisi I: Editorial Poster & Asymmetric Split Ledger).
 * Fokus langsung pada aksi Mulai Sesi Latihan, konsistensi 7 hari vertikal, dan Tantangan Mingguan.
 */
class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var latestWeeklySessionsCount = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)
        val dao = FitPulseDatabase.getInstance(requireContext()).fitPulseDao()

        if (savedInstanceState == null) {
            MotionHelper.revealEntrance(binding.homeContentRoot, baseDurationMs = 240L, translateDp = 6f)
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
                val weeklyGoal = ProfilePrefsManager(ctx).getWeeklyGoal()

                // 1. Quiet Masthead Level & Total XP
                binding.tvLevelMeta.text = getString(
                    R.string.home_level_meta_format,
                    snapshot.currentLevel,
                    snapshot.totalXp
                )

                // 2. Asymmetric Left Column: Monumental Ratio + 7 Vertical Day Ticks
                binding.tvWeeklyRatio.text = getString(
                    R.string.home_weekly_ratio_format,
                    snapshot.currentWeekSessionCount,
                    weeklyGoal
                )
                binding.tvWeeklyCount.text = getString(
                    R.string.home_weekly_sessions_format,
                    snapshot.currentWeekSessionCount,
                    weeklyGoal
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

                // 3. Asymmetric Right Column: 3-Segment Challenge Rule
                val activeSegColor = ContextCompat.getColor(
                    ctx,
                    if (snapshot.isWeeklyChallengeCompleted) R.color.fp_accent_volt else R.color.fp_text_ivory
                )
                val inactiveSegColor = ContextCompat.getColor(ctx, R.color.fp_rule_hairline)

                challengeSegments.forEachIndexed { index, segView ->
                    val filled = index < snapshot.weeklyChallengeProgress
                    segView.setBackgroundColor(if (filled) activeSegColor else inactiveSegColor)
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
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val ctx = requireContext()
        val profilePrefs = ProfilePrefsManager(ctx)
        val settings = SettingsManager(ctx)
        val goal = profilePrefs.getWeeklyGoal()

        binding.tvGreeting.text = getString(
            R.string.greeting_named_format,
            profilePrefs.getName()
        )
        binding.tvGreeting.setTextSize(TypedValue.COMPLEX_UNIT_SP, settings.bodyTextSizeSp())
        binding.tvWeeklyRatio.text = getString(
            R.string.home_weekly_ratio_format,
            latestWeeklySessionsCount,
            goal
        )
        binding.tvWeeklyCount.text = getString(
            R.string.home_weekly_sessions_format,
            latestWeeklySessionsCount,
            goal
        )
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
