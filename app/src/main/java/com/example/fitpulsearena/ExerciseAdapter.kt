package com.example.fitpulsearena

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fitpulsearena.databinding.ItemExerciseLibraryBinding
import java.util.Locale

/**
 * Adapter RecyclerView katalog latihan editorial dengan penomoran sekuensial
 * dan fotografi selektif hanya pada gerakan compound utama (Praktek_13 Sec 08).
 */
class ExerciseAdapter(
    private val onExerciseClick: (ExerciseEntity) -> Unit
) : ListAdapter<ExerciseEntity, ExerciseAdapter.ExerciseViewHolder>(DIFF) {

    class ExerciseViewHolder(
        private val binding: ItemExerciseLibraryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int, item: ExerciseEntity, onExerciseClick: (ExerciseEntity) -> Unit) {
            binding.tvExerciseIndex.text = String.format(Locale.US, "%02d", position + 1)
            binding.tvExerciseName.text = item.name
            binding.tvExerciseSubtitle.text = "${item.targetMuscle} · ${item.equipment}"
            binding.tvExerciseSetsReps.text = "${item.defaultSets}×${item.defaultReps}"

            val thumbKey = ExerciseLibraryHelper.compoundThumbnailKey(item.name)
            if (thumbKey != null) {
                binding.ivExerciseThumb.isVisible = true
                binding.ivExerciseThumb.setImageResource(
                    when (thumbKey) {
                        "bench" -> R.drawable.img_ref_bench_press
                        else -> R.drawable.img_ref_deadlift_grip
                    }
                )
            } else {
                binding.ivExerciseThumb.isVisible = false
            }

            binding.rowExerciseRoot.setOnClickListener {
                onExerciseClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val binding = ItemExerciseLibraryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExerciseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        holder.bind(position, getItem(position), onExerciseClick)
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ExerciseEntity>() {
            override fun areItemsTheSame(lama: ExerciseEntity, baru: ExerciseEntity): Boolean =
                lama.id == baru.id

            override fun areContentsTheSame(lama: ExerciseEntity, baru: ExerciseEntity): Boolean =
                lama == baru
        }
    }
}
