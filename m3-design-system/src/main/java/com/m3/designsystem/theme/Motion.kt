package com.m3.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** Mouvement de l'identité M3 d'origine. ReadYou utilise MotionScheme.expressive() du thème. */
object M3Motion {
    const val fast = 120
    const val standard = 220
    const val emphasized = 320
    val standardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val emphasizedEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f) // inchangé (M3 d'origine)
}
