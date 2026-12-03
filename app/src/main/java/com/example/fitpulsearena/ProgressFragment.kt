package com.example.fitpulsearena

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fitpulsearena.databinding.FragmentProgressBinding
import kotlinx.coroutines.launch

/**
 * Tab 3 — Cerita Progres Latihan (C - Hybrid):
 * Kartu insight gelap 24dp dengan grafik 8 minggu di dalamnya (bar minggu ini Volt),
 * tiga kartu milestone tonal 20dp, daftar riwayat sesi sebagai kartu, dan empty state serasi.
 */
class ProgressFragment : Fragment(R.layout.fragment_progress) {

    private var hasAnimatedInitialChart = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentProgressBinding.bind(view)
        val dao = FitPulseDatabase.getInstance(requireContext()).fitPulseDao()

        val historyAdapter = SessionHistoryAdapter()
        binding.rvSessionHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSessionHistory.adapter = historyAdapter

        binding.btnEmptyExploreTrain.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.menu_train)
        }

        val weekBarViews: List<View> = listOf(
            binding.barWeek1,
            binding.barWeek2,
            binding.barWeek3,
            binding.barWeek4,
            binding.barWeek5,
            binding.barWeek6,
            binding.barWeek7,
            binding.barWeek8
        )

        viewLifecycleOwner.lifecycleScope.launch {
            dao.observeAllSessions().collect { sessions ->
                val ctx = requireContext()
                val isEmpty = sessions.isEmpty()
                binding.containerProgressEmpty.isVisible = isEmpty
                binding.containerProgressPopulated.isVisible = !isEmpty

                if (isEmpty) {
                    historyAdapter.submitList(emptyList())
                    if (!hasAnimatedInitialChart && savedInstanceState == null) {
                        hasAnimatedInitialChart = true
                        MotionHelper.revealEntrance(binding.containerProgressEmpty)
                    }
                    return@collect
                }

                val shouldAnimate = !hasAnimatedInitialChart && savedInstanceState == null
                hasAnimatedInitialChart = true

                val snapshot = ProgressionHelper.evaluate(sessions)
                val weeklyGoal = ProfilePrefsManager(ctx).getWeeklyGoal()
                val eightWeekCounts = ProgressionHelper.computeEightWeekSessionCounts(sessions)

                if (shouldAnimate) {
                    MotionHelper.revealStaggered(
                        listOf(
                            binding.cardProgressHero,
                            binding.rowProgressMilestones,
                            binding.cardProgressLevelXp,
                            binding.rvSessionHistory
                        )
                    )
                }

                // 1. Dominant Performance Insight in Dark Hero Card (400ms Count-Up)
                val sessionsFmt = ctx.getString(R.string.progress_dominant_sessions_format)
                if (shouldAnimate) {
                    MotionHelper.animateCountUp(
                        binding.tvStatTotalWorkouts,
                        snapshot.totalCompletedWorkouts
                    ) { count -> String.format(sessionsFmt, count) }
                } else {
                    binding.tvStatTotalWorkouts.text = String.format(
                        sessionsFmt,
                        snapshot.totalCompletedWorkouts
                    )
                }
                binding.tvDominantSubInsight.text = getString(
                    R.string.progress_dominant_sub_format,
                    snapshot.currentWeekSessionCount,
                    weeklyGoal,
                    snapshot.totalDurationMinutes,
                    snapshot.totalCompletedSets
                )

                // 2. 8-Week Vertical Bar Chart Inside Dark Card
                binding.tvChartTargetLabel.text = getString(
                    R.string.progress_chart_target_format,
                    weeklyGoal
                )
                val maxBarScale = maxOf(weeklyGoal + 1, eightWeekCounts.maxOrNull() ?: 4, 4)
                val density = ctx.resources.displayMetrics.density
                val maxBarHeightPx = (86f * density).toInt()
                val minBarHeightPx = (14f * density).toInt()

                eightWeekCounts.forEachIndexed { idx, count ->
                    val barView = weekBarViews[idx]
                    val targetHeight = if (count <= 0) {
                        minBarHeightPx
                    } else {
                        ((count.toFloat() / maxBarScale.toFloat()) * maxBarHeightPx)
                            .toInt()
                            .coerceIn(minBarHeightPx, maxBarHeightPx)
                    }
                    val lp = barView.layoutParams
                    lp.height = targetHeight
                    barView.layoutParams = lp
                }
                binding.tvCurrentWeekBarCount.text = eightWeekCounts.last().toString()
                if (shouldAnimate) {
                    MotionHelper.growBarsFromBottom(weekBarViews)
                }

                // 3. Level/XP Card & 3 Milestone Cards
                binding.tvProgressLevelLine.text = getString(
                    R.string.progress_level_line_format,
                    snapshot.currentLevel,
                    snapshot.totalXp,
                    snapshot.currentLevel * snapshot.xpPerLevel
                )
                binding.progressProgressLevelXp.max = snapshot.xpPerLevel
                if (shouldAnimate) {
                    MotionHelper.animateProgress(
                        binding.progressProgressLevelXp,
                        snapshot.xpInCurrentLevel
                    )
                } else {
                    binding.progressProgressLevelXp.progress = snapshot.xpInCurrentLevel
                }

                val activeColor = ContextCompat.getColor(ctx, R.color.fp_text_ivory)
                val mutedColor = ContextCompat.getColor(ctx, R.color.fp_text_muted)

                fun bindMilestone(
                    badgeTv: TextView,
                    titleTv: TextView,
                    defaultBadge: String,
                    baseResId: Int,
                    unlocked: Boolean
                ) {
                    badgeTv.text = if (unlocked) "✓" else defaultBadge
                    badgeTv.setTextColor(if (unlocked) activeColor else mutedColor)
                    titleTv.text = getString(baseResId)
                    titleTv.setTextColor(if (unlocked) activeColor else mutedColor)
                }

                bindMilestone(
                    binding.tvMilestoneFirstBadge,
                    binding.tvMilestoneFirstTitle,
                    "01",
                    R.string.milestone_first_pulse_title,
                    snapshot.unlockedFirstPulse
                )
                bindMilestone(
                    binding.tvMilestoneWeeklyBadge,
                    binding.tvMilestoneWeeklyTitle,
                    "${weeklyGoal}x",
                    R.string.milestone_weekly_title,
                    snapshot.unlockedWeeklyFinisher
                )
                bindMilestone(
                    binding.tvMilestoneDedicatedBadge,
                    binding.tvMilestoneDedicatedTitle,
                    "10",
                    R.string.milestone_dedicated_title,
                    snapshot.unlockedDedicatedAthlete
                )

                // 4. Recent Sessions Cards
                historyAdapter.submitList(sessions)
            }
        }
    }
}
