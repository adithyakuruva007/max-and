package com.inspiredandroid.max.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

/**
 * Shared Material 3 emphasized navigation motion specs for screen and settings transitions.
 * Pure horizontal slide + subtle fade; zero shadows, gradients, or bounce.
 */
object MaxMotion {
    // Material 3 Emphasized easing curves.
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    const val OVERLAY_ENTER_MS = 280
    const val OVERLAY_EXIT_MS = 220
    const val SUBSCREEN_ENTER_MS = 260
    const val SUBSCREEN_EXIT_MS = 200
    const val TITLE_FADE_MS = 180

    fun screenEnter(): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { fullWidth -> fullWidth },
            animationSpec = tween(OVERLAY_ENTER_MS, easing = EmphasizedDecelerate),
        ) + fadeIn(
            initialAlpha = 0.88f,
            animationSpec = tween(OVERLAY_ENTER_MS, easing = EmphasizedDecelerate),
        )

    fun screenExit(): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { fullWidth -> fullWidth },
            animationSpec = tween(OVERLAY_EXIT_MS, easing = EmphasizedAccelerate),
        ) + fadeOut(
            targetAlpha = 0.88f,
            animationSpec = tween(OVERLAY_EXIT_MS, easing = EmphasizedAccelerate),
        )

    fun navForwardEnter(): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { fullWidth -> fullWidth },
            animationSpec = tween(OVERLAY_ENTER_MS, easing = EmphasizedDecelerate),
        ) + fadeIn(
            initialAlpha = 0.9f,
            animationSpec = tween(OVERLAY_ENTER_MS, easing = EmphasizedDecelerate),
        )

    fun navForwardExit(): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth / 4 },
            animationSpec = tween(OVERLAY_EXIT_MS, easing = EmphasizedAccelerate),
        ) + fadeOut(
            targetAlpha = 0.9f,
            animationSpec = tween(OVERLAY_EXIT_MS, easing = EmphasizedAccelerate),
        )

    fun navPopEnter(): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth / 4 },
            animationSpec = tween(OVERLAY_ENTER_MS, easing = EmphasizedDecelerate),
        ) + fadeIn(
            initialAlpha = 0.9f,
            animationSpec = tween(OVERLAY_ENTER_MS, easing = EmphasizedDecelerate),
        )

    fun navPopExit(): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { fullWidth -> fullWidth },
            animationSpec = tween(OVERLAY_EXIT_MS, easing = EmphasizedAccelerate),
        ) + fadeOut(
            targetAlpha = 0.9f,
            animationSpec = tween(OVERLAY_EXIT_MS, easing = EmphasizedAccelerate),
        )

    fun sharedAxisXForward(): ContentTransform =
        (slideInHorizontally(
            initialOffsetX = { fullWidth -> fullWidth / 3 },
            animationSpec = tween(SUBSCREEN_ENTER_MS, easing = EmphasizedDecelerate),
        ) + fadeIn(
            animationSpec = tween(SUBSCREEN_ENTER_MS, easing = EmphasizedDecelerate),
        )) togetherWith (slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth / 3 },
            animationSpec = tween(SUBSCREEN_EXIT_MS, easing = EmphasizedAccelerate),
        ) + fadeOut(
            animationSpec = tween(SUBSCREEN_EXIT_MS, easing = EmphasizedAccelerate),
        ))

    fun sharedAxisXBack(): ContentTransform =
        (slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth / 3 },
            animationSpec = tween(SUBSCREEN_ENTER_MS, easing = EmphasizedDecelerate),
        ) + fadeIn(
            animationSpec = tween(SUBSCREEN_ENTER_MS, easing = EmphasizedDecelerate),
        )) togetherWith (slideOutHorizontally(
            targetOffsetX = { fullWidth -> fullWidth / 3 },
            animationSpec = tween(SUBSCREEN_EXIT_MS, easing = EmphasizedAccelerate),
        ) + fadeOut(
            animationSpec = tween(SUBSCREEN_EXIT_MS, easing = EmphasizedAccelerate),
        ))
}
