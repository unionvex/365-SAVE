package com.example.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

/**
 * Centralized motion system for 365 SAVE — 2027.
 * All screen transitions, sheet reveals, button feedback, and progress
 * animations reuse these consistent duration and easing tokens and honor
 * the user's reduced-motion preference.
 */
object MotionTokens {
    const val FAST_MS = 140
    const val STANDARD_MS = 220
    const val PAGE_MS = 280
    const val PAGE_EXIT_MS = 190
    const val MODAL_MS = 260
    const val PROGRESS_MS = 560
    const val COUNTER_MS = 520
    const val CELEBRATION_HOLD_MS = 2600L

    val StandardEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val ExitEasing = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)

    val SpringSnappy = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
    val SpringGentle = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun tabTransition(reducedMotion: Boolean): ContentTransform =
        if (reducedMotion) {
            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
        } else {
            fadeIn(tween(STANDARD_MS, easing = StandardEasing)) togetherWith
                fadeOut(tween(FAST_MS, easing = ExitEasing))
        }

    fun stepTransition(forward: Boolean, reducedMotion: Boolean): ContentTransform =
        if (reducedMotion) {
            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
        } else if (forward) {
            (slideInHorizontally(tween(PAGE_MS, easing = StandardEasing)) { it / 8 } +
                fadeIn(tween(STANDARD_MS, easing = StandardEasing))) togetherWith
                (slideOutHorizontally(tween(PAGE_EXIT_MS, easing = ExitEasing)) { -it / 8 } +
                    fadeOut(tween(FAST_MS, easing = ExitEasing)))
        } else {
            (slideInHorizontally(tween(PAGE_MS, easing = StandardEasing)) { -it / 8 } +
                fadeIn(tween(STANDARD_MS, easing = StandardEasing))) togetherWith
                (slideOutHorizontally(tween(PAGE_EXIT_MS, easing = ExitEasing)) { it / 8 } +
                    fadeOut(tween(FAST_MS, easing = ExitEasing)))
        }
}
