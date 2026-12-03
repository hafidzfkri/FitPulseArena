package com.example.fitpulsearena

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fitpulsearena.databinding.ItemSessionHistoryBinding

/**
 * Adapter RecyclerView untuk menampilkan riwayat sesi latihan selesai dari Room Flow (Praktek_13).
 */
class SessionHistoryAdapter :
    ListAdapter<WorkoutSessionEntity, SessionHistoryAdapter.SessionViewHolder>(DIFF) {

    class SessionViewHolder(
        private val binding: ItemSessionHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(session: WorkoutSessionEntity) {
            val ctx = binding.root.context
            binding.tvHistoryWorkoutTitle.text = session.workoutTitle
            binding.tvHistoryMeta.text = ctx.getString(
                R.string.history_row_meta_format,
                WorkoutSessionCalculator.formatDisplayDate(session.completedAt),
                session.durationMinutes,
                session.summaryNote
            )
            binding.tvHistoryXpBadge.text = ctx.getString(
                R.string.summary_stat_xp_value,
                session.xpEarned
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemSessionHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<WorkoutSessionEntity>() {
            override fun areItemsTheSame(
                oldItem: WorkoutSessionEntity,
                newItem: WorkoutSessionEntity
            ): Boolean = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: WorkoutSessionEntity,
                newItem: WorkoutSessionEntity
            ): Boolean = oldItem == newItem
        }
    }
}
