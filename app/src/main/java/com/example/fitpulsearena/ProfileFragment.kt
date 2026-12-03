package com.example.fitpulsearena

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.fitpulsearena.databinding.DialogEditProfileBinding
import com.example.fitpulsearena.databinding.FragmentProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Tab 4 — Profil C - Hybrid:
 * Avatar bulat Volt berinisial, nama condensed + bar XP, tiga kartu metrik (Tinggi/Berat/Target),
 * tombol outline "Ubah profil", dan satu kartu pengaturan dengan MaterialSwitch bertema (Praktek_4, 6, 7, & 11).
 */
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var suppressDarkModeSwitchCallback = false
    private var hasAnimatedInitialXp = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        val ctx = requireContext()
        val profilePrefs = ProfilePrefsManager(ctx)
        val settings = SettingsManager(ctx)
        val dao = FitPulseDatabase.getInstance(ctx).fitPulseDao()

        if (savedInstanceState == null) {
            MotionHelper.revealStaggered(
                listOf(
                    binding.profileIdentityBlock,
                    binding.rowProfileMetrics,
                    binding.btnEditProfile,
                    binding.cardProfileSettings
                )
            )
        }

        renderProfileHeaderAndTiles(profilePrefs)
        renderSettingsRows(settings)
        applyDynamicTextScale(settings)

        // Observe Level & XP for Header Bar (400ms Count-Up + Smooth XP Bar Fill)
        viewLifecycleOwner.lifecycleScope.launch {
            dao.observeAllSessions().collect { sessions ->
                val snapshot = ProgressionHelper.evaluate(sessions)
                val shouldAnimate = !hasAnimatedInitialXp && savedInstanceState == null
                hasAnimatedInitialXp = true
                val xpFmt = ctx.getString(R.string.profile_level_xp_format)
                val lvl = snapshot.currentLevel
                if (shouldAnimate) {
                    MotionHelper.animateCountUp(binding.tvProfileLevelXp, snapshot.totalXp) { xpVal ->
                        String.format(xpFmt, lvl, xpVal)
                    }
                    binding.progressProfileXp.max = snapshot.xpPerLevel
                    MotionHelper.animateProgress(binding.progressProfileXp, snapshot.xpInCurrentLevel)
                } else {
                    binding.tvProfileLevelXp.text = String.format(xpFmt, lvl, snapshot.totalXp)
                    binding.progressProfileXp.max = snapshot.xpPerLevel
                    binding.progressProfileXp.progress = snapshot.xpInCurrentLevel
                }
            }
        }

        // 1. Edit Profil & Metrik Tubuh (BMI) melalui Tombol Outline / Kartu Tinggi & Berat
        val openEditListener = View.OnClickListener {
            showEditProfileDialog(profilePrefs)
        }
        binding.btnEditProfile.setOnClickListener(openEditListener)
        binding.cardProfileHeight.setOnClickListener(openEditListener)
        binding.cardProfileWeight.setOnClickListener(openEditListener)

        // 2. Target Mingguan (2x / 3x / 4x)
        binding.rowWeeklyGoal.setOnClickListener {
            val options = arrayOf(
                getString(R.string.profile_goal_2x),
                getString(R.string.profile_goal_3x),
                getString(R.string.profile_goal_4x)
            )
            val currentIdx = when (profilePrefs.getWeeklyGoal()) {
                2 -> 0
                4 -> 2
                else -> 1
            }
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.profile_dialog_goal_title)
                .setSingleChoiceItems(options, currentIdx) { dialog, which ->
                    val newGoal = when (which) {
                        0 -> 2
                        2 -> 4
                        else -> 3
                    }
                    saveQuickTrainingPreference(profilePrefs, weeklyGoal = newGoal)
                    renderProfileHeaderAndTiles(profilePrefs)
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        // 3. Fokus Area Otot (Multi-Choice Upper / Lower / Core)
        binding.rowFocusAreas.setOnClickListener {
            val labels = arrayOf(
                getString(R.string.profile_focus_upper),
                getString(R.string.profile_focus_lower),
                getString(R.string.profile_focus_core)
            )
            val checked = booleanArrayOf(
                profilePrefs.isFocusUpper(),
                profilePrefs.isFocusLower(),
                profilePrefs.isFocusCore()
            )
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.profile_dialog_focus_title)
                .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                    checked[which] = isChecked
                }
                .setPositiveButton(R.string.btn_save_exercise) { _, _ ->
                    saveQuickTrainingPreference(
                        profilePrefs,
                        focusUpper = checked[0],
                        focusLower = checked[1],
                        focusCore = checked[2]
                    )
                    renderProfileHeaderAndTiles(profilePrefs)
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        // 4. Durasi Istirahat Bawaan (30s / 60s / 90s)
        binding.rowDefaultRest.setOnClickListener {
            val options = resources.getStringArray(R.array.rest_duration_options)
            val currentIdx = ProfileValidator.spinnerIndexForRestSeconds(
                profilePrefs.getDefaultRestSeconds()
            )
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.profile_dialog_rest_title)
                .setSingleChoiceItems(options, currentIdx) { dialog, which ->
                    val restSec = ProfileValidator.restSecondsForSpinnerIndex(which)
                    saveQuickTrainingPreference(profilePrefs, defaultRestSeconds = restSec)
                    renderProfileHeaderAndTiles(profilePrefs)
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        // 5. MaterialSwitch Mode Gelap + Pengingat + Auto-Start Rest
        binding.swDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (suppressDarkModeSwitchCallback) return@setOnCheckedChangeListener
            val targetTheme = if (isChecked) {
                SettingsManager.THEME_DARK
            } else {
                SettingsManager.THEME_LIGHT
            }
            if (settings.getTheme() != targetTheme) {
                settings.setTheme(targetTheme)
                SettingsManager.applyAppThemeAndLocale(ctx)
            }
        }

        binding.swAutoStartRest.setOnCheckedChangeListener { _, isChecked ->
            if (profilePrefs.isAutoStartRestEnabled() != isChecked) {
                saveQuickTrainingPreference(profilePrefs, autoStartRest = isChecked)
            }
        }

        // 6. Nearby Gym & Workout Spots (Google Maps & GPS)
        binding.btnOpenGymFinder.setOnClickListener {
            startActivity(Intent(ctx, GymSpotMapActivity::class.java))
        }

        // 7. Pengaturan Aplikasi: Bahasa, Tema, Ukuran Teks, Pengingat
        binding.rowLanguage.setOnClickListener {
            val langs = arrayOf(
                getString(R.string.settings_lang_id),
                getString(R.string.settings_lang_en)
            )
            val currentIdx = if (settings.getLanguage() == SettingsManager.LANG_EN) 1 else 0
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.profile_dialog_language_title)
                .setSingleChoiceItems(langs, currentIdx) { dialog, which ->
                    val targetLang = if (which == 1) SettingsManager.LANG_EN else SettingsManager.LANG_ID
                    dialog.dismiss()
                    if (settings.getLanguage() != targetLang) {
                        settings.setLanguage(targetLang)
                        SettingsManager.applyAppThemeAndLocale(ctx)
                    }
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        binding.rowTheme.setOnClickListener {
            val themes = arrayOf(
                getString(R.string.settings_theme_dark),
                getString(R.string.settings_theme_light)
            )
            val currentIdx = if (settings.getTheme() == SettingsManager.THEME_LIGHT) 1 else 0
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.profile_dialog_theme_title)
                .setSingleChoiceItems(themes, currentIdx) { dialog, which ->
                    val targetTheme = if (which == 1) {
                        SettingsManager.THEME_LIGHT
                    } else {
                        SettingsManager.THEME_DARK
                    }
                    dialog.dismiss()
                    if (settings.getTheme() != targetTheme) {
                        settings.setTheme(targetTheme)
                        SettingsManager.applyAppThemeAndLocale(ctx)
                    }
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        binding.rowTextSize.setOnClickListener {
            val sizes = arrayOf(
                getString(R.string.settings_size_small),
                getString(R.string.settings_size_medium),
                getString(R.string.settings_size_large)
            )
            val currentIdx = when (settings.getTextSize()) {
                SettingsManager.SIZE_SMALL -> 0
                SettingsManager.SIZE_LARGE -> 2
                else -> 1
            }
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.profile_dialog_text_size_title)
                .setSingleChoiceItems(sizes, currentIdx) { dialog, which ->
                    val targetSize = when (which) {
                        0 -> SettingsManager.SIZE_SMALL
                        2 -> SettingsManager.SIZE_LARGE
                        else -> SettingsManager.SIZE_MEDIUM
                    }
                    settings.setTextSize(targetSize)
                    renderSettingsRows(settings)
                    applyDynamicTextScale(settings)
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        binding.swWorkoutReminder.setOnCheckedChangeListener { _, isChecked ->
            if (settings.isReminderEnabled() != isChecked) {
                settings.setReminderEnabled(isChecked)
            }
        }

        // 8. Reset Seluruh Data Lokal
        binding.btnResetAllData.setOnClickListener {
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.dialog_reset_all_title)
                .setMessage(R.string.dialog_reset_all_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.dialog_btn_confirm_reset) { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        dao.clearAllSessions()
                        profilePrefs.resetProfile()
                        settings.resetSettings()
                        Toast.makeText(
                            ctx,
                            getString(R.string.toast_reset_complete),
                            Toast.LENGTH_SHORT
                        ).show()
                        SettingsManager.applyAppThemeAndLocale(ctx)
                        requireActivity().recreate()
                    }
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        val settings = SettingsManager(requireContext())
        renderSettingsRows(settings)
        applyDynamicTextScale(settings)
    }

    private fun showEditProfileDialog(profilePrefs: ProfilePrefsManager) {
        val ctx = requireContext()
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)
        dialogBinding.etProfileName.setText(profilePrefs.getName())
        dialogBinding.etProfileWeight.setText(profilePrefs.getWeightInput())
        dialogBinding.etProfileHeight.setText(profilePrefs.getHeightInput())

        val dialog = MaterialAlertDialogBuilder(ctx)
            .setTitle(R.string.profile_dialog_edit_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.profile_btn_save, null)
            .setNegativeButton(R.string.btn_cancel, null)
            .create()

        dialog.setOnShowListener {
            val saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveBtn.isEnabled = dialogBinding.swConfirmProfileSave.isChecked
            dialogBinding.swConfirmProfileSave.setOnCheckedChangeListener { _, isChecked ->
                saveBtn.isEnabled = isChecked
            }

            saveBtn.setOnClickListener {
                val validation = ProfileValidator.validateProfileInputs(
                    name = dialogBinding.etProfileName.text?.toString().orEmpty(),
                    weightInput = dialogBinding.etProfileWeight.text?.toString().orEmpty(),
                    heightInput = dialogBinding.etProfileHeight.text?.toString().orEmpty()
                )
                if (!validation.isValid) {
                    if (validation.errorField == "NAME_REQUIRED") {
                        dialogBinding.etProfileName.error = getString(R.string.error_profile_name_required)
                        dialogBinding.etProfileName.requestFocus()
                    } else {
                        dialogBinding.etProfileWeight.error = getString(R.string.error_profile_bmi_range)
                        dialogBinding.etProfileWeight.requestFocus()
                    }
                    return@setOnClickListener
                }

                profilePrefs.saveProfile(
                    name = validation.cleanName,
                    weightKgInput = dialogBinding.etProfileWeight.text?.toString().orEmpty(),
                    heightCmInput = dialogBinding.etProfileHeight.text?.toString().orEmpty(),
                    weeklyGoal = profilePrefs.getWeeklyGoal(),
                    focusUpper = profilePrefs.isFocusUpper(),
                    focusLower = profilePrefs.isFocusLower(),
                    focusCore = profilePrefs.isFocusCore(),
                    defaultRestSeconds = profilePrefs.getDefaultRestSeconds(),
                    autoStartRest = profilePrefs.isAutoStartRestEnabled()
                )
                renderProfileHeaderAndTiles(profilePrefs)
                Toast.makeText(ctx, getString(R.string.toast_profile_saved), Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun saveQuickTrainingPreference(
        profilePrefs: ProfilePrefsManager,
        weeklyGoal: Int = profilePrefs.getWeeklyGoal(),
        focusUpper: Boolean = profilePrefs.isFocusUpper(),
        focusLower: Boolean = profilePrefs.isFocusLower(),
        focusCore: Boolean = profilePrefs.isFocusCore(),
        defaultRestSeconds: Int = profilePrefs.getDefaultRestSeconds(),
        autoStartRest: Boolean = profilePrefs.isAutoStartRestEnabled()
    ) {
        profilePrefs.saveProfile(
            name = profilePrefs.getName(),
            weightKgInput = profilePrefs.getWeightInput(),
            heightCmInput = profilePrefs.getHeightInput(),
            weeklyGoal = weeklyGoal,
            focusUpper = focusUpper,
            focusLower = focusLower,
            focusCore = focusCore,
            defaultRestSeconds = defaultRestSeconds,
            autoStartRest = autoStartRest
        )
    }

    private fun renderProfileHeaderAndTiles(profilePrefs: ProfilePrefsManager) {
        val name = profilePrefs.getName()
        val weightStr = profilePrefs.getWeightInput()
        val heightStr = profilePrefs.getHeightInput()
        val weeklyGoal = profilePrefs.getWeeklyGoal()
        val restSec = profilePrefs.getDefaultRestSeconds()

        binding.tvProfileAthleteName.text = name.uppercase(Locale.getDefault())
        val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
        binding.tvProfileInitial.text = initial

        binding.tvProfileHeightValue.text = getString(
            R.string.profile_metric_cm_format,
            heightStr.ifBlank { "—" }
        )
        binding.tvProfileWeightValue.text = getString(
            R.string.profile_metric_kg_format,
            weightStr.ifBlank { "—" }
        )
        binding.tvWeeklyGoalValue.text = getString(
            R.string.profile_metric_sessions_format,
            weeklyGoal
        )

        val bmiVal = ProfileValidator.calculateBmi(
            weightKg = weightStr.toDoubleOrNull() ?: 0.0,
            heightCm = heightStr.toDoubleOrNull() ?: 0.0
        )
        val bmiFormatted = if (bmiVal != null) {
            val catLabel = when (ProfileValidator.bmiCategoryCode(bmiVal)) {
                "UNDERWEIGHT" -> getString(R.string.bmi_cat_underweight)
                "NORMAL" -> getString(R.string.bmi_cat_normal)
                "OVERWEIGHT" -> getString(R.string.bmi_cat_overweight)
                else -> getString(R.string.bmi_cat_obese)
            }
            getString(R.string.bmi_badge_format, bmiVal, catLabel)
        } else {
            getString(R.string.bmi_badge_unset)
        }
        binding.tvProfileBmiBadge.text = bmiFormatted

        val formattedTime = profilePrefs.formatLastUpdated()
        binding.tvProfileLastSaved.text = if (formattedTime != null) {
            getString(R.string.profile_last_updated_format, formattedTime)
        } else {
            getString(R.string.profile_last_updated_never)
        }

        val focusList = buildList {
            if (profilePrefs.isFocusUpper()) add("Upper")
            if (profilePrefs.isFocusLower()) add("Lower")
            if (profilePrefs.isFocusCore()) add("Core")
        }
        val focusSummary = if (focusList.isEmpty()) {
            getString(R.string.profile_focus_general)
        } else {
            focusList.joinToString(" · ")
        }
        binding.tvFocusValue.text = "$focusSummary ›"
        binding.tvRestValue.text = getString(R.string.profile_row_rest_value, restSec)
        binding.swAutoStartRest.isChecked = profilePrefs.isAutoStartRestEnabled()
    }

    private fun renderSettingsRows(settings: SettingsManager) {
        val isDark = settings.getTheme() == SettingsManager.THEME_DARK
        suppressDarkModeSwitchCallback = true
        binding.swDarkMode.isChecked = isDark
        suppressDarkModeSwitchCallback = false

        binding.tvLanguageValue.text = if (settings.getLanguage() == SettingsManager.LANG_EN) {
            "${getString(R.string.settings_lang_en)} ›"
        } else {
            "${getString(R.string.settings_lang_id)} ›"
        }
        binding.tvThemeValue.text = if (!isDark) {
            "${getString(R.string.settings_short_light)} ›"
        } else {
            "${getString(R.string.settings_short_dark)} ›"
        }
        binding.tvTextSizeValue.text = when (settings.getTextSize()) {
            SettingsManager.SIZE_SMALL -> "${getString(R.string.settings_size_small)} ›"
            SettingsManager.SIZE_LARGE -> "${getString(R.string.settings_size_large)} ›"
            else -> "${getString(R.string.settings_size_medium)} ›"
        }
        binding.swWorkoutReminder.isChecked = settings.isReminderEnabled()
    }

    private fun applyDynamicTextScale(settings: SettingsManager) {
        binding.tvProfileAthleteName.setTextSize(
            TypedValue.COMPLEX_UNIT_SP,
            settings.titleTextSizeSp() + 11f
        )
        binding.tvProfileLevelXp.setTextSize(
            TypedValue.COMPLEX_UNIT_SP,
            settings.bodyTextSizeSp()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
