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
 * Tab 3 — Cerita Progres Latihan: 1 Insight Utama, 1 Grafik Batang Frekuensi 8 Minggu,
 * 3 Pencapaian Tipografis Tanpa Heksagon, serta Empty State Terarah (Praktek_1 & Praktek_13).
 */
class ProgressFragment : Fragment(R.layout.fragment_progress) {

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
                    return@collect
                }

                val snapshot = ProgressionHelper.evaluate(sessions)
                val weeklyGoal = ProfilePrefsManager(ctx).getWeeklyGoal()
                val eightWeekCounts = ProgressionHelper.computeEightWeekSessionCounts(sessions)

                // 1. Dominant Performance Insight
                binding.tvStatTotalWorkouts.text = getString(
                    R.string.progress_dominant_sessions_format,
                    snapshot.totalCompletedWorkouts
                )
                binding.tvDominantSubInsight.text = getString(
                    R.string.progress_dominant_sub_format,
                    snapshot.currentWeekSessionCount,
                    weeklyGoal,
                    snapshot.totalDurationMinutes,
                    snapshot.totalCompletedSets
                )

                // 2. 8-Week Vertical Bar Chart
                binding.tvChartTargetLabel.text = getString(
                    R.string.progress_chart_target_format,
                    weeklyGoal
                )
                val maxBarScale = maxOf(weeklyGoal + 1, eightWeekCounts.maxOrNull() ?: 4, 4)
                val density = ctx.resources.displayMetrics.density
                val maxBarHeightPx = (86f * density).toInt()
                val minBarHeightPx = (6f * density).toInt()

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

                // 3. Level/XP Line & 3 Typographic Milestones
                binding.tvProgressLevelLine.text = getString(
                    R.string.progress_level_line_format,
                    snapshot.currentLevel,
                    snapshot.totalXp,
                    snapshot.currentLevel * snapshot.xpPerLevel
                )
                binding.progressProgressLevelXp.max = snapshot.xpPerLevel
                binding.progressProgressLevelXp.progress = snapshot.xpInCurrentLevel

                val activeColor = ContextCompat.getColor(ctx, R.color.fp_text_ivory)
                val mutedColor = ContextCompat.getColor(ctx, R.color.fp_text_muted)

                fun bindMilestone(tv: TextView, baseResId: Int, unlocked: Boolean) {
                    val base = getString(baseResId)
                    tv.text = if (unlocked) "$base ✓" else base
                    tv.setTextColor(if (unlocked) activeColor else mutedColor)
                }

                bindMilestone(
                    binding.tvMilestoneFirstTitle,
                    R.string.milestone_first_pulse_title,
                    snapshot.unlockedFirstPulse
                )
                bindMilestone(
                    binding.tvMilestoneWeeklyTitle,
                    R.string.milestone_weekly_title,
                    snapshot.unlockedWeeklyFinisher
                )
                bindMilestone(
                    binding.tvMilestoneDedicatedTitle,
                    R.string.milestone_dedicated_title,
                    snapshot.unlockedDedicatedAthlete
                )

                // 4. Recent Sessions Ledger
                historyAdapter.submitList(sessions)
            }
        }
    }
}
