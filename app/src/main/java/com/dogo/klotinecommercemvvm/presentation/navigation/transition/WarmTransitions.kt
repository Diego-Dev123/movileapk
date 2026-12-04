package com.dogo.klotinecommercemvvm.presentation.navigation.transition

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally


object WarmTransitions {

    private const val DURATION_MS = 320
    private const val FADE_OUT_MS = 180

    //easeOutQuint: arranque ágil, final suave
    private val Warm = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    val enter: EnterTransition =
        fadeIn(tween(DURATION_MS, easing = Warm)) +
            slideInHorizontally(tween(DURATION_MS, easing = Warm)) { it / 10 } +
            scaleIn(tween(DURATION_MS, easing = Warm), initialScale = 0.96f)

    val exit: ExitTransition =
        fadeOut(tween(FADE_OUT_MS, easing = Warm)) +
            slideOutHorizontally(tween(DURATION_MS, easing = Warm)) { -it / 14 } +
            scaleOut(tween(DURATION_MS, easing = Warm), targetScale = 0.97f)

    val popEnter: EnterTransition =
        fadeIn(tween(DURATION_MS, easing = Warm)) +
            slideInHorizontally(tween(DURATION_MS, easing = Warm)) { -it / 14 } +
            scaleIn(tween(DURATION_MS, easing = Warm), initialScale = 0.97f)

    val popExit: ExitTransition =
        fadeOut(tween(FADE_OUT_MS, easing = Warm)) +
            slideOutHorizontally(tween(DURATION_MS, easing = Warm)) { it / 10 } +
            scaleOut(tween(DURATION_MS, easing = Warm), targetScale = 0.96f)
}
