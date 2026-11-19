package com.m3.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Thème central M3.
 * accentColor surcharge la couleur primaire sans remplacer les fonds/surfaces.
 */
@Composable
fun M3Theme(
    darkTheme: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val base = if (darkTheme) TokenDark else TokenLight
    val scheme = if (accentColor == null) base else {
        val onAccent = if (accentColor.luminance() > 0.5f) Color.Black else Color.White
        base.copy(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = if (darkTheme) 0.22f else 0.16f),
            onPrimaryContainer = if (darkTheme) accentColor else Color(0xFF172B47)
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = M3Typography,
        shapes = TokenShapes,
        content = content
    )
}
