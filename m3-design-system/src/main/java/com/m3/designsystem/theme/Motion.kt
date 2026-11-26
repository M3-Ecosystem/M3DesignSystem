package com.m3.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** Durées et courbes de mouvement propres à chaque identité visuelle. */
object M3Motion {
    const val fast = 120
    const val standard = 220
    const val emphasized = 320
    val standardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val emphasizedEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

object ReadYouMotion {
    const val fast = 150
    const val standard = 300
    const val emphasized = 450
    val standardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val emphasizedEasing: Easing = CubicBezierEasing(0.18f, 0f, 0f, 1f)
}
