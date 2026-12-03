package com.example.fitpulsearena

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import android.view.View
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.animation.PathInterpolatorCompat
import androidx.core.view.doOnLayout

/**
 * Sistem Motion Terpusat FitPulse Arena (C - Hybrid: FAST · PURPOSEFUL · CONTROLLED · ATHLETIC).
 * Mematuhi preferensi aksesibilitas Android (ANIMATOR_DURATION_SCALE) dan hanya
 * menganimasikan properti transformasi (translation, scale) & alpha dengan kurva EASE_OUT_ATHLETIC.
 */
object MotionHelper {

    const val MAX_STAGGER_ITEMS = 5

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

    fun capStaggerCount(itemCount: Int): Int =
        itemCount.coerceIn(0, MAX_STAGGER_ITEMS)

    fun duration(context: Context, baseDurationMs: Long): Long =
        resolveDurationMillis(baseDurationMs, getSystemAnimatorScale(context))

    /**
     * Animasi masuk halus satu kesatuan (150-300 ms, alpha + translateY).
     */
    fun revealEntrance(view: View, baseDurationMs: Long = 220L, translateDp: Float = 8f) {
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
     * Kartu masuk bertahap (stagger 40 ms, alpha + translateY 8dp, dibatasi maksimal 5 elemen).
     */
    fun revealStaggered(
        views: List<View>,
        staggerMs: Long = 40L,
        baseDurationMs: Long = 220L,
        translateDp: Float = 8f
    ) {
        if (views.isEmpty()) return
        val ctx = views.first().context
        val dur = duration(ctx, baseDurationMs)
        val stepDelay = duration(ctx, staggerMs)

        if (dur == 0L) {
            views.forEach { v ->
                v.animate().cancel()
                v.alpha = 1f
                v.translationY = 0f
            }
            return
        }

        val animatedCount = capStaggerCount(views.size)
        val dy = translateDp * ctx.resources.displayMetrics.density

        views.forEachIndexed { index, v ->
            v.animate().cancel()
            if (index < animatedCount) {
                v.alpha = 0f
                v.translationY = dy
                v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(index * stepDelay)
                    .setDuration(dur)
                    .setInterpolator(EASE_OUT_ATHLETIC)
                    .start()
            } else {
                v.alpha = 1f
                v.translationY = 0f
            }
        }
    }

    /**
     * Count-up angka 400 ms untuk level/XP, sesi, menit, dll. Menampilkan nilai akhir langsung jika reduced motion.
     */
    fun animateCountUp(
        textView: TextView,
        targetValue: Int,
        baseDurationMs: Long = 400L,
        formatter: (Int) -> String = { it.toString() }
    ): ValueAnimator? {
        (textView.getTag(R.id.tag_motion_animator) as? ValueAnimator)?.cancel()
        val dur = duration(textView.context, baseDurationMs)
        if (dur == 0L || targetValue <= 0) {
            textView.text = formatter(targetValue)
            textView.setTag(R.id.tag_motion_animator, null)
            return null
        }

        val animator = ValueAnimator.ofInt(0, targetValue).apply {
            duration = dur
            interpolator = EASE_OUT_ATHLETIC
            addUpdateListener { anim ->
                textView.text = formatter(anim.animatedValue as Int)
            }
            start()
        }
        textView.setTag(R.id.tag_motion_animator, animator)
        return animator
    }

    /**
     * Mengisi ring / bar progres dari 0 secara halus (260 ms, EASE_OUT_ATHLETIC).
     */
    fun animateProgress(
        progressBar: ProgressBar,
        targetProgress: Int,
        baseDurationMs: Long = 260L
    ): ValueAnimator? {
        (progressBar.getTag(R.id.tag_motion_animator) as? ValueAnimator)?.cancel()
        val dur = duration(progressBar.context, baseDurationMs)
        if (dur == 0L || targetProgress <= 0) {
            progressBar.progress = targetProgress
            progressBar.setTag(R.id.tag_motion_animator, null)
            return null
        }

        val animator = ValueAnimator.ofInt(0, targetProgress).apply {
            duration = dur
            interpolator = EASE_OUT_ATHLETIC
            addUpdateListener { anim ->
                progressBar.progress = anim.animatedValue as Int
            }
            start()
        }
        progressBar.setTag(R.id.tag_motion_animator, animator)
        return animator
    }

    /**
     * Menumbuhkan bar grafik mingguan dari bawah (scaleY 0 -> 1 dengan pivotY bawah, tanpa animasi layout).
     */
    fun growBarsFromBottom(
        bars: List<View>,
        staggerMs: Long = 25L,
        baseDurationMs: Long = 240L
    ) {
        if (bars.isEmpty()) return
        val ctx = bars.first().context
        val dur = duration(ctx, baseDurationMs)
        val stepDelay = duration(ctx, staggerMs)

        if (dur == 0L) {
            bars.forEach { bar ->
                bar.animate().cancel()
                bar.scaleY = 1f
            }
            return
        }

        bars.forEachIndexed { index, bar ->
            bar.animate().cancel()
            bar.scaleY = 0f
            bar.doOnLayout { laidOut ->
                laidOut.pivotY = laidOut.height.toFloat()
                laidOut.animate()
                    .scaleY(1f)
                    .setStartDelay(index * stepDelay)
                    .setDuration(dur)
                    .setInterpolator(EASE_OUT_ATHLETIC)
                    .start()
            }
        }
    }

    /**
     * Animasi memanjang halus untuk titik indikator set aktif (scaleX tanpa mengubah layout per frame).
     */
    fun animateElongatedDot(dotView: View, baseDurationMs: Long = 200L) {
        val dur = duration(dotView.context, baseDurationMs)
        dotView.animate().cancel()
        if (dur == 0L) {
            dotView.scaleX = 1f
            return
        }
        dotView.pivotX = 0f
        dotView.scaleX = 0.36f
        dotView.animate()
            .scaleX(1f)
            .setDuration(dur)
            .setInterpolator(EASE_OUT_ATHLETIC)
            .start()
    }

    /**
     * Umpan balik skala singkat saat tombol Selesai Set ditekan (centang singkat).
     */
    fun pulseCheckButton(button: View, baseDurationMs: Long = 180L) {
        val dur = duration(button.context, baseDurationMs)
        button.animate().cancel()
        if (dur == 0L) {
            button.scaleX = 1f
            button.scaleY = 1f
            return
        }
        button.scaleX = 0.97f
        button.scaleY = 0.97f
        button.animate()
            .scaleX(1f)
            .scaleY(1f)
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
