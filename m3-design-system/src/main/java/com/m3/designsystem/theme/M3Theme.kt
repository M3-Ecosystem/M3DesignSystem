package com.m3.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class M3ThemeStyle { Original, ReadYou }

/** Identifie l'identité visuelle active pour les composants qui ont besoin d'une variante dédiée. */
val LocalM3ThemeStyle = staticCompositionLocalOf { M3ThemeStyle.Original }

/**
 * Thème historique. Conservé pour la compatibilité des applications déjà intégrées.
 * Les nouveaux projets peuvent utiliser M3OriginalTheme explicitement.
 */
@Composable
fun M3Theme(
    darkTheme: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) = M3OriginalTheme(darkTheme, accentColor, content)

/** Identité M3 originale : palette, formes et typographie historiques. */
@Composable
fun M3OriginalTheme(
    darkTheme: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val base = if (darkTheme) TokenDark else TokenLight
    CompositionLocalProvider(LocalM3ThemeStyle provides M3ThemeStyle.Original) {
        MaterialTheme(
            colorScheme = base.withAccent(accentColor, darkTheme),
            typography = M3Typography,
            shapes = TokenShapes,
            content = content
        )
    }
}

/** Identité ReadYou : indépendante de M3OriginalTheme. */
@Composable
fun ReadYouTheme(
    darkTheme: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val base = if (darkTheme) ReadYouDarkColors else ReadYouLightColors
    CompositionLocalProvider(LocalM3ThemeStyle provides M3ThemeStyle.ReadYou) {
        MaterialTheme(
            colorScheme = base.withAccent(accentColor, darkTheme),
            typography = ReadYouTypography,
            shapes = ReadYouShapes,
            content = content
        )
    }
}

private fun androidx.compose.material3.ColorScheme.withAccent(
    accentColor: Color?,
    darkTheme: Boolean
): androidx.compose.material3.ColorScheme {
    if (accentColor == null) return this
    val onAccent = if (accentColor.luminance() > 0.5f) Color(0xFF101010) else Color.White
    return copy(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = accentColor.copy(alpha = if (darkTheme) 0.28f else 0.18f),
        onPrimaryContainer = if (darkTheme) Color.White else Color(0xFF172414)
    )
}
