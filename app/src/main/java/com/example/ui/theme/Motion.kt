package com.example.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically

/**
 * Unified native motion design system for 365 SAVE — 2027.
 * Preserves Phase 1 GPU-friendly performance while ensuring every page, card,
 * selection, modal, loading, and status change shares one cohesive motion language.
 *
 * Tuned durations:
 * - Press:     120ms (instant tactile response, zero action delay)
 * - Feedback:  160ms (micro selection/state confirmation)
 * - Tab:       200ms (fade + subtle vertical translate, no white flashes)
 * - Page:      260ms (controlled horizontal slide + fade)
 * - Modal:     220ms (sheet/dialog entrance & exit)
 * - Progress:  600ms (rings & bars)
 */
object MotionTokens {
    const val PRESS_MS = 120
    const val FAST_MS = 160
    const val TAB_MS = 200
    const val STANDARD_MS = 200
    const val PAGE_MS = 260
    const val PAGE_EXIT_MS = 180
    const val MODAL_MS = 220
    const val PROGRESS_MS = 600
    const val COUNTER_MS = 220
    const val LOADING_PULSE_MS = 1100
    const val CELEBRATION_HOLD_MS = 2400L
    const val DOUBLE_TAP_GUARD_MS = 300L

    // Signature tactile feedback scales & dimming
    const val PRESS_SCALE_PRIMARY = 0.968f
    const val PRESS_SCALE_SECONDARY = 0.974f
    const val PRESS_SCALE_CARD = 0.985f
    const val PRESS_SCALE_TILE = 0.94f
    const val PRESS_SCALE_NAV = 0.93f
    const val PRESS_ALPHA = 0.88f
    const val PRESS_ALPHA_SECONDARY = 0.85f
    const val MODAL_SCRIM_ALPHA = 0.68f

    // Signature smooth deceleration curve: cubic-bezier(0.22, 1, 0.36, 1)
    val StandardEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val ExitEasing = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)

    // Controlled non-bouncy springs for occasional subtle accents
    val SpringSnappy = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    val SpringGentle = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun pressTween(reducedMotion: Boolean) =
        if (reducedMotion) tween<Float>(0) else tween(PRESS_MS, easing = StandardEasing)

    fun selectionTween(reducedMotion: Boolean) =
        if (reducedMotion) tween<Float>(0) else tween(FAST_MS, easing = StandardEasing)

    fun modalTween(reducedMotion: Boolean) =
        if (reducedMotion) tween<Float>(0) else tween(MODAL_MS, easing = StandardEasing)

    /**
     * Subtle fade + vertical micro-translate transition for main tab and page changes.
     * Clips size cleanly and fades out exiting content rapidly so old pages never linger.
     */
    fun tabTransition(reducedMotion: Boolean): ContentTransform =
        if (reducedMotion) {
            ContentTransform(
                targetContentEnter = fadeIn(tween(0)),
                initialContentExit = fadeOut(tween(0)),
                sizeTransform = SizeTransform(clip = true)
            )
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(tween(TAB_MS, easing = StandardEasing)) +
                    slideInVertically(tween(TAB_MS, easing = StandardEasing)) { it / 28 },
                initialContentExit = fadeOut(tween(FAST_MS, easing = ExitEasing)) +
                    slideOutVertically(tween(FAST_MS, easing = ExitEasing)) { -it / 42 },
                sizeTransform = SizeTransform(clip = true)
            )
        }

    /**
     * Directional fade + horizontal translate for multi-step flows (Onboarding, drill-ins).
     */
    fun stepTransition(forward: Boolean, reducedMotion: Boolean): ContentTransform =
        if (reducedMotion) {
            ContentTransform(
                targetContentEnter = fadeIn(tween(0)),
                initialContentExit = fadeOut(tween(0)),
                sizeTransform = SizeTransform(clip = true)
            )
        } else if (forward) {
            ContentTransform(
                targetContentEnter = slideInHorizontally(tween(PAGE_MS, easing = StandardEasing)) { it / 12 } +
                    fadeIn(tween(TAB_MS, easing = StandardEasing)),
                initialContentExit = slideOutHorizontally(tween(PAGE_EXIT_MS, easing = ExitEasing)) { -it / 12 } +
                    fadeOut(tween(FAST_MS, easing = ExitEasing)),
                sizeTransform = SizeTransform(clip = true)
            )
        } else {
            ContentTransform(
                targetContentEnter = slideInHorizontally(tween(PAGE_MS, easing = StandardEasing)) { -it / 12 } +
                    fadeIn(tween(TAB_MS, easing = StandardEasing)),
                initialContentExit = slideOutHorizontally(tween(PAGE_EXIT_MS, easing = ExitEasing)) { it / 12 } +
                    fadeOut(tween(FAST_MS, easing = ExitEasing)),
                sizeTransform = SizeTransform(clip = true)
            )
        }

    /**
     * Accurate numeric transition for currency totals:
     * Never interpolates through misleading intermediate rupee balances — transitions
     * cleanly from the previous exact value to the new exact value.
     */
    fun amountTransition(reducedMotion: Boolean): ContentTransform =
        if (reducedMotion) {
            ContentTransform(
                targetContentEnter = fadeIn(tween(0)),
                initialContentExit = fadeOut(tween(0)),
                sizeTransform = SizeTransform(clip = false)
            )
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(tween(COUNTER_MS, easing = StandardEasing)) +
                    slideInVertically(tween(COUNTER_MS, easing = StandardEasing)) { it / 4 },
                initialContentExit = fadeOut(tween(FAST_MS, easing = ExitEasing)) +
                    slideOutVertically(tween(FAST_MS, easing = ExitEasing)) { -it / 5 },
                sizeTransform = SizeTransform(clip = false)
            )
        }

    /**
     * Subtle completion/badge/empty-state transition using fade + micro-scale.
     */
    fun statusTransition(reducedMotion: Boolean): ContentTransform =
        if (reducedMotion) {
            ContentTransform(
                targetContentEnter = fadeIn(tween(0)),
                initialContentExit = fadeOut(tween(0)),
                sizeTransform = SizeTransform(clip = true)
            )
        } else {
            ContentTransform(
                targetContentEnter = fadeIn(tween(TAB_MS, easing = StandardEasing)) +
                    scaleIn(initialScale = 0.98f, animationSpec = tween(TAB_MS, easing = StandardEasing)),
                initialContentExit = fadeOut(tween(FAST_MS, easing = ExitEasing)),
                sizeTransform = SizeTransform(clip = true)
            )
        }
}
