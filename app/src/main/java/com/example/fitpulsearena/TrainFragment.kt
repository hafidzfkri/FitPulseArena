package com.example.fitpulsearena

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fitpulsearena.databinding.DialogAddExerciseBinding
import com.example.fitpulsearena.databinding.FragmentTrainBinding
import com.example.fitpulsearena.databinding.ItemPresetFeaturedBinding
import com.example.fitpulsearena.databinding.ItemPresetLedgerRowBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Tab 2 — Katalog Latih (C - Hybrid):
 * Baris chip filter 36dp, kartu rekomendasi gelap 24dp dengan tombol play bulat Volt,
 * daftar kartu preset tonal 20dp, dan indeks gerakan Room Database (Praktek_13).
 */
class TrainFragment : Fragment(R.layout.fragment_train) {

    private var cachedAllExercises: List<ExerciseEntity> = emptyList()
    private var activeFocusFilter: String = ExerciseLibraryHelper.FILTER_ALL

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentTrainBinding.bind(view)
        val dao = FitPulseDatabase.getInstance(requireContext()).fitPulseDao()

        if (savedInstanceState == null) {
            // Staggered entrance applied after preset cards are inflated below (<= 5 elements)
        }

        binding.btnTrainingTips.setOnClickListener {
            startActivity(Intent(requireContext(), TrainingTipsActivity::class.java))
        }

        // 1. Render Preset Workouts: Featured Dark Card + Tonal Preset Cards
        binding.containerTrainPresets.removeAllViews()
        PresetWorkoutsData.programs.forEachIndexed { index, program ->
            val metaText = getString(
                R.string.train_preset_meta_format,
                program.estimatedMinutes,
                program.exercises.size
            )
            if (index == 0) {
                val featuredBinding = ItemPresetFeaturedBinding.inflate(
                    layoutInflater,
                    binding.containerTrainPresets,
                    false
                )
                featuredBinding.tvFeaturedIndex.text = String.format(Locale.US, "%02d", index + 1)
                featuredBinding.tvFeaturedTitle.text = program.displayCode
                featuredBinding.tvFeaturedSubtitle.text = metaText
                featuredBinding.rowFeaturedPresetRoot.setOnClickListener {
                    openPresetDetail(program.id)
                }
                featuredBinding.btnFeaturedPlay.setOnClickListener {
                    startActivity(ActiveWorkoutActivity.createIntent(requireContext(), program.id))
                }
                binding.containerTrainPresets.addView(featuredBinding.root)
            } else {
                val rowBinding = ItemPresetLedgerRowBinding.inflate(
                    layoutInflater,
                    binding.containerTrainPresets,
                    false
                )
                rowBinding.tvRowIndex.text = String.format(Locale.US, "%02d", index + 1)
                rowBinding.tvRowTitle.text = program.displayCode
                rowBinding.tvRowSubtitle.text = metaText
                rowBinding.tvRowTag.text = program.categoryTag
                rowBinding.rowPresetRoot.setOnClickListener {
                    openPresetDetail(program.id)
                }
                binding.containerTrainPresets.addView(rowBinding.root)
            }
        }

        if (savedInstanceState == null) {
            val presetCards = (0 until binding.containerTrainPresets.childCount).map {
                binding.containerTrainPresets.getChildAt(it)
            }
            MotionHelper.revealStaggered(
                buildList {
                    add(binding.tvTrainTitle)
                    addAll(presetCards)
                    add(binding.rvExerciseLibrary)
                }
            )
        }

        // 2. Setup RecyclerView + ExerciseAdapter (ListAdapter + DiffUtil)
        val exerciseAdapter = ExerciseAdapter { exercise ->
            val detail = WorkoutDetailFragment.newInstanceForExercise(
                name = exercise.name,
                muscleAndEquipment = "${exercise.targetMuscle} · ${exercise.equipment}",
                sets = exercise.defaultSets,
                reps = exercise.defaultReps,
                instruction = exercise.instructions
            )
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, detail)
                .addToBackStack("detail")
                .commit()
        }
        binding.rvExerciseLibrary.layoutManager = LinearLayoutManager(requireContext())
        binding.rvExerciseLibrary.adapter = exerciseAdapter

        // 3. Fungsi pencarian SQLite LIKE + Filter Fokus Otot
        fun refreshDisplayedCatalog() {
            val rawQuery = binding.etSearchExercise.text?.toString()?.trim().orEmpty()
            viewLifecycleOwner.lifecycleScope.launch {
                val baseList = if (rawQuery.isEmpty()) {
                    cachedAllExercises
                } else {
                    dao.searchExercises(ExerciseLibraryHelper.formatLikeQuery(rawQuery))
                }
                val filtered = ExerciseLibraryHelper.filterExercisesByFocus(
                    exercises = baseList,
                    focusFilter = activeFocusFilter,
                    searchQuery = ""
                )
                exerciseAdapter.submitList(filtered)
                binding.tvEmptyExerciseSearch.isVisible = filtered.isEmpty() && cachedAllExercises.isNotEmpty()
            }
        }

        fun updateFilterTabsUi() {
            val ctx = requireContext()
            val selectedFg = ContextCompat.getColor(ctx, R.color.fp_on_chip_on)
            val unselectedFg = ContextCompat.getColor(ctx, R.color.fp_on_chip)
            val fontSelected = ResourcesCompat.getFont(ctx, R.font.archivo_semibold)
            val fontUnselected = ResourcesCompat.getFont(ctx, R.font.archivo_medium)

            val tabs: List<Pair<String, TextView>> = listOf(
                ExerciseLibraryHelper.FILTER_ALL to binding.tvFilterAll,
                ExerciseLibraryHelper.FILTER_UPPER to binding.tvFilterUpper,
                ExerciseLibraryHelper.FILTER_LOWER to binding.tvFilterLower,
                ExerciseLibraryHelper.FILTER_CORE to binding.tvFilterCore
            )
            tabs.forEach { (key, chipView) ->
                val selected = activeFocusFilter == key
                chipView.setBackgroundResource(
                    if (selected) R.drawable.bg_chip_selected else R.drawable.bg_chip
                )
                chipView.setTextColor(if (selected) selectedFg else unselectedFg)
                chipView.typeface = if (selected) fontSelected else fontUnselected
            }
        }

        updateFilterTabsUi()

        binding.tabFilterAll.setOnClickListener {
            activeFocusFilter = ExerciseLibraryHelper.FILTER_ALL
            updateFilterTabsUi()
            refreshDisplayedCatalog()
        }
        binding.tabFilterUpper.setOnClickListener {
            activeFocusFilter = ExerciseLibraryHelper.FILTER_UPPER
            updateFilterTabsUi()
            refreshDisplayedCatalog()
        }
        binding.tabFilterLower.setOnClickListener {
            activeFocusFilter = ExerciseLibraryHelper.FILTER_LOWER
            updateFilterTabsUi()
            refreshDisplayedCatalog()
        }
        binding.tabFilterCore.setOnClickListener {
            activeFocusFilter = ExerciseLibraryHelper.FILTER_CORE
            updateFilterTabsUi()
            refreshDisplayedCatalog()
        }

        binding.btnSearchExercise.setOnClickListener { refreshDisplayedCatalog() }
        binding.etSearchExercise.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                refreshDisplayedCatalog()
                true
            } else {
                false
            }
        }
        binding.etSearchExercise.doAfterTextChanged { refreshDisplayedCatalog() }

        // 4. Tambah gerakan baru ke Room Database
        binding.btnAddExercise.setOnClickListener {
            showAddExerciseDialog(dao)
        }

        // 5. Seed 10 gerakan inti bila kosong, lalu amati Flow secara reaktif
        viewLifecycleOwner.lifecycleScope.launch {
            ExerciseLibraryHelper.ensureSeeded(dao)
            dao.observeAllExercises().collect { exercises ->
                cachedAllExercises = exercises
                binding.tvExerciseCount.text = getString(
                    R.string.train_exercise_count_format,
                    exercises.size
                )
                refreshDisplayedCatalog()
            }
        }
    }

    private fun openPresetDetail(workoutId: String) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, WorkoutDetailFragment.newInstance(workoutId))
            .addToBackStack("detail")
            .commit()
    }

    private fun showAddExerciseDialog(dao: FitPulseDao) {
        val dialogBinding = DialogAddExerciseBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_add_exercise_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.btn_save_exercise, null)
            .setNegativeButton(R.string.btn_cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newExercise = ExerciseLibraryHelper.buildNewExercise(
                    name = dialogBinding.etNewExerciseName.text?.toString().orEmpty(),
                    targetMuscle = dialogBinding.etNewExerciseMuscle.text?.toString().orEmpty(),
                    equipment = dialogBinding.etNewExerciseEquipment.text?.toString().orEmpty(),
                    setsInput = dialogBinding.etNewExerciseSets.text?.toString().orEmpty(),
                    repsInput = dialogBinding.etNewExerciseReps.text?.toString().orEmpty(),
                    instructions = dialogBinding.etNewExerciseInstructions.text?.toString().orEmpty()
                )
                if (newExercise == null) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.toast_exercise_fields_required),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                viewLifecycleOwner.lifecycleScope.launch {
                    dao.insertExercise(newExercise)
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.toast_exercise_saved),
                        Toast.LENGTH_SHORT
                    ).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}
