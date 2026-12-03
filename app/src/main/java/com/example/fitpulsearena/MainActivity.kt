package com.example.fitpulsearena

import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.fitpulsearena.databinding.ActivityMainBinding
import com.google.android.material.transition.MaterialFadeThrough

/**
 * Single-Activity Host dengan Material 3 Pill BottomNavigationView 4-Tab (Praktek_10),
 * transisi MaterialFadeThrough 200 ms, serta cold-start Splash "ENTER THE ARENA".
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        SettingsManager.applyAppThemeAndLocale(this)
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashView ->
                splashView.remove()
            }
        }

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { nav, insets ->
            nav.setPadding(0, nav.paddingTop, 0, nav.paddingBottom)
            insets
        }

        if (savedInstanceState == null) {
            replacePrimaryTab(HomeFragment(), animateFade = false)
            maybePlayEnterTheArenaSplash()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val previousItemId = binding.bottomNav.selectedItemId
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            if (item.itemId != previousItemId) {
                binding.bottomNav.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }

            when (item.itemId) {
                R.id.menu_home -> {
                    replacePrimaryTab(HomeFragment())
                    true
                }
                R.id.menu_train -> {
                    replacePrimaryTab(TrainFragment())
                    true
                }
                R.id.menu_progress -> {
                    replacePrimaryTab(ProgressFragment())
                    true
                }
                R.id.menu_profile -> {
                    replacePrimaryTab(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    fun navigateToTab(menuItemId: Int) {
        binding.bottomNav.selectedItemId = menuItemId
    }

    private fun replacePrimaryTab(fragment: Fragment, animateFade: Boolean = true) {
        val dur = if (animateFade) MotionHelper.duration(this, 200L) else 0L
        if (dur > 0L) {
            val current = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            current?.exitTransition = MaterialFadeThrough().apply { duration = dur }
            fragment.enterTransition = MaterialFadeThrough().apply { duration = dur }
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun maybePlayEnterTheArenaSplash() {
        if (hasShownColdSplashThisProcess) return
        hasShownColdSplashThisProcess = true

        if (MotionHelper.isReducedMotionEnabled(this)) {
            binding.overlayArenaSplash.isVisible = false
            return
        }

        val splash = binding.overlayArenaSplash
        splash.isVisible = true
        splash.alpha = 1f

        val density = resources.displayMetrics.density
        val liftPx = 10f * density

        listOf(
            binding.tvSplashEdition,
            binding.tvSplashFitpulse,
            binding.rowSplashArena,
            binding.tvSplashTagline
        ).forEach { v ->
            v.alpha = 0f
            v.translationY = liftPx
        }
        binding.viewSplashRule.pivotX = 0f
        binding.viewSplashRule.scaleX = 0f

        val stepDur = MotionHelper.duration(this, 240L)
        val fadeOutDur = MotionHelper.duration(this, 190L)

        binding.tvSplashEdition.animate()
            .alpha(1f).translationY(0f)
            .setStartDelay(40L)
            .setDuration(stepDur)
            .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
            .start()

        binding.tvSplashFitpulse.animate()
            .alpha(1f).translationY(0f)
            .setStartDelay(90L)
            .setDuration(stepDur)
            .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
            .start()

        binding.rowSplashArena.animate()
            .alpha(1f).translationY(0f)
            .setStartDelay(210L)
            .setDuration(stepDur)
            .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
            .start()

        binding.viewSplashRule.animate()
            .scaleX(1f)
            .setStartDelay(260L)
            .setDuration(stepDur)
            .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
            .start()

        binding.tvSplashTagline.animate()
            .alpha(1f).translationY(0f)
            .setStartDelay(360L)
            .setDuration(stepDur)
            .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
            .start()

        // Total sequence ~790ms (<= 820ms), seamlessly revealing Home underneath
        splash.animate()
            .alpha(0f)
            .setStartDelay(600L)
            .setDuration(fadeOutDur)
            .setInterpolator(MotionHelper.EASE_OUT_ATHLETIC)
            .withEndAction {
                splash.isVisible = false
            }
            .start()
    }

    companion object {
        private var hasShownColdSplashThisProcess = false
    }
}
