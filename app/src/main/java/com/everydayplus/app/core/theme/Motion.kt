package com.everydayplus.app.core.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween

val EverydayEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

object Motion {
    const val SPLASH_DURATION = 700
    const val SCREEN_TRANSITION_DURATION = 320
    const val BUTTON_PRESS_DURATION = 90
    const val THEME_CROSSFADE_DURATION = 400

    fun <T> standard(durationMillis: Int = SCREEN_TRANSITION_DURATION) =
        tween<T>(durationMillis = durationMillis, easing = EverydayEasing)
}
