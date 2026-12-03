package com.example.fitpulsearena

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.fitpulsearena.databinding.FragmentWorkoutDetailBinding
import com.example.fitpulsearena.databinding.ItemDetailExerciseStepBinding

/**
 * Sub-fragment rincian program latihan & teknik gerakan (Praktek_10: Bundle arguments & Back Stack).
 * Tidak menggunakan parameter di constructor agar aman saat rotasi layar.
 */
class WorkoutDetailFragment : Fragment(R.layout.fragment_workout_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentWorkoutDetailBinding.bind(view)

        val mode = arguments?.getString(ARG_MODE).orEmpty()
        val uiModel = if (mode == MODE_SINGLE_EXERCISE) {
            WorkoutDetailResolver.resolveSingleExercise(
                name = arguments?.getString(ARG_EXERCISE_NAME).orEmpty(),
                muscleAndEquipment = arguments?.getString(ARG_EXERCISE_MUSCLE_EQUIP).orEmpty(),
                sets = arguments?.getInt(ARG_EXERCISE_SETS, 3) ?: 3,
                reps = arguments?.getInt(ARG_EXERCISE_REPS, 10) ?: 10,
                instruction = arguments?.getString(ARG_EXERCISE_INSTRUCTION).orEmpty()
            )
        } else {
            val workoutId = arguments?.getString(ARG_WORKOUT_ID).orEmpty()
            WorkoutDetailResolver.resolvePreset(workoutId)
        }

        binding.tvDetailMeta.text = uiModel.metaLine
        binding.tvDetailHeading.text = uiModel.displayHeading
        binding.tvDetailSubtitle.text = uiModel.subtitle
        binding.tvDetailSummary.text = uiModel.summary
        binding.tvDetailSummary.isVisible = mode != MODE_SINGLE_EXERCISE

        binding.containerDetailSteps.removeAllViews()
        uiModel.steps.forEach { step ->
            val stepBinding = ItemDetailExerciseStepBinding.inflate(
                layoutInflater,
                binding.containerDetailSteps,
                false
            )
            stepBinding.tvStepNumber.text = String.format("%02d", step.stepNumber)
            stepBinding.tvStepName.text = step.name
            stepBinding.tvStepSetsReps.text = step.setsRepsBadge
            stepBinding.tvStepMuscleEquip.text = step.muscleAndEquipment
            stepBinding.tvStepInstruction.text = step.instruction
            binding.containerDetailSteps.addView(stepBinding.root)
        }

        binding.btnBackDetail.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnStartFromDetail.isVisible = uiModel.canStartSession
        binding.btnStartFromDetail.setOnClickListener {
            val program = PresetWorkoutsData.findById(uiModel.workoutId)
                ?: PresetWorkoutsData.programs.first()
            startActivity(ActiveWorkoutActivity.createIntent(requireContext(), program.id))
        }
    }

    companion object {
        private const val ARG_MODE = "arg_mode"
        private const val MODE_PRESET = "preset"
        private const val MODE_SINGLE_EXERCISE = "single_exercise"

        private const val ARG_WORKOUT_ID = "arg_workout_id"
        private const val ARG_EXERCISE_NAME = "arg_exercise_name"
        private const val ARG_EXERCISE_MUSCLE_EQUIP = "arg_exercise_muscle_equip"
        private const val ARG_EXERCISE_SETS = "arg_exercise_sets"
        private const val ARG_EXERCISE_REPS = "arg_exercise_reps"
        private const val ARG_EXERCISE_INSTRUCTION = "arg_exercise_instruction"

        fun newInstance(workoutId: String): WorkoutDetailFragment {
            return WorkoutDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_MODE, MODE_PRESET)
                    putString(ARG_WORKOUT_ID, workoutId)
                }
            }
        }

        fun newInstanceForExercise(
            name: String,
            muscleAndEquipment: String,
            sets: Int,
            reps: Int,
            instruction: String
        ): WorkoutDetailFragment {
            return WorkoutDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_MODE, MODE_SINGLE_EXERCISE)
                    putString(ARG_EXERCISE_NAME, name)
                    putString(ARG_EXERCISE_MUSCLE_EQUIP, muscleAndEquipment)
                    putInt(ARG_EXERCISE_SETS, sets)
                    putInt(ARG_EXERCISE_REPS, reps)
                    putString(ARG_EXERCISE_INSTRUCTION, instruction)
                }
            }
        }
    }
}
