package com.example.fitpulsearena

import android.content.Context
import android.provider.Settings
import android.view.View
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import androidx.core.view.animation.PathInterpolatorCompat

/**
 * Sistem Motion Terpusat FitPulse Arena (FAST · PURPOSEFUL · CONTROLLED · ATHLETIC).
 * Mematuhi preferensi aksesibilitas Android (ANIMATOR_DURATION_SCALE) dan hanya
 * menganimasikan properti transformasi & opasitas dengan kurva ease-out kuat.
 */
object MotionHelper {

    val EASE_OUT_ATHLETIC: Interpolator by lazy {
        PathInterpolatorCompat.create(0.23f, 1f, 0.32f, 1f)
    }

    val LINEAR: Interpolator by lazy { LinearInterpolator() }

    fun getSystemAnimatorScale(context: Context): Float {
        return try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Throwable) {
            1f
        }
    }

    fun isReducedMotionEnabled(context: Context): Boolean =
        getSystemAnimatorScale(context) <= 0.01f

    fun resolveDurationMillis(baseDurationMs: Long, animatorDurationScale: Float): Long {
        if (animatorDurationScale <= 0.01f || baseDurationMs <= 0L) return 0L
        return (baseDurationMs * animatorDurationScale).toLong().coerceAtLeast(1L)
    }

    fun duration(context: Context, baseDurationMs: Long): Long =
        resolveDurationMillis(baseDurationMs, getSystemAnimatorScale(context))

    /**
     * Animasi masuk halus satu kesatuan (tanpa scale(0) dan tanpa stagger panjang).
     */
    fun revealEntrance(view: View, baseDurationMs: Long = 240L, translateDp: Float = 8f) {
        val dur = duration(view.context, baseDurationMs)
        view.animate().cancel()
        if (dur == 0L) {
            view.alpha = 1f
            view.translationY = 0f
            view.scaleX = 1f
            view.scaleY = 1f
            return
        }
        val dy = translateDp * view.resources.displayMetrics.density
        view.alpha = 0f
        view.translationY = dy
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(dur)
            .setInterpolator(EASE_OUT_ATHLETIC)
            .start()
    }

    /**
     * Transisi horizontal terarah saat berganti urutan gerakan pada Active Workout.
     */
    fun slideExerciseTransition(view: View, movingForward: Boolean, baseDurationMs: Long = 210L) {
        val dur = duration(view.context, baseDurationMs)
        view.animate().cancel()
        if (dur == 0L) {
            view.alpha = 1f
            view.translationX = 0f
            return
        }
        val offsetPx = (if (movingForward) 16f else -16f) * view.resources.displayMetrics.density
        view.alpha = 0.25f
        view.translationX = offsetPx
        view.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(dur)
            .setInterpolator(EASE_OUT_ATHLETIC)
            .start()
    }
}
