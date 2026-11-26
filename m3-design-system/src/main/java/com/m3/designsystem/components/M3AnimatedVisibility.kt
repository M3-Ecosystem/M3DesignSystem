package com.m3.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3Motion
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.ReadYouMotion

/**
 * Transition verticale cohérente avec l'identité visuelle active.
 * Le contenu reste composé uniquement lorsqu'il est visible.
 */
@Composable
fun M3AnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    val duration = if (readYou) ReadYouMotion.standard else M3Motion.standard
    val easing = if (readYou) ReadYouMotion.standardEasing else M3Motion.standardEasing

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(durationMillis = duration, easing = easing)) +
            expandVertically(tween(durationMillis = duration, easing = easing)),
        exit = fadeOut(tween(durationMillis = duration, easing = easing)) +
            shrinkVertically(tween(durationMillis = duration, easing = easing)),
        content = content
    )
}
