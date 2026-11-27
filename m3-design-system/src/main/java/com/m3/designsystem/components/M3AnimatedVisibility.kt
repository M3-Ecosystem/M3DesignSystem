package com.m3.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.readyou.RYExtensibleVisibility
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3Motion
import com.m3.designsystem.theme.M3ThemeStyle

/**
 * Transition verticale cohérente avec l'identité visuelle active.
 * ReadYou : RYExtensibleVisibility (ressorts du MotionScheme expressif). M3 d'origine : tweens inchangés.
 */
@Composable
fun M3AnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        RYExtensibleVisibility(visible = visible, modifier = modifier, content = content)
    } else {
        val duration = M3Motion.standard
        val easing = M3Motion.standardEasing
        AnimatedVisibility(
            visible = visible,
            modifier = modifier,
            enter = fadeIn(tween(duration, easing = easing)) + expandVertically(tween(duration, easing = easing)),
            exit = fadeOut(tween(duration, easing = easing)) + shrinkVertically(tween(duration, easing = easing)),
            content = content
        )
    }
}
