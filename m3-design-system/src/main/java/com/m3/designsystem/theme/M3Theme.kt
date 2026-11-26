package com.m3.designsystem.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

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
) = M3AdaptiveTheme(
    style = M3ThemeStyle.Original,
    darkTheme = darkTheme,
    accentColor = accentColor,
    content = content
)

/** Identité ReadYou : indépendante de M3OriginalTheme. */
@Composable
fun ReadYouTheme(
    darkTheme: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) = M3AdaptiveTheme(
    style = M3ThemeStyle.ReadYou,
    darkTheme = darkTheme,
    accentColor = accentColor,
    content = content
)

/**
 * Point d'entrée avancé permettant d'activer les couleurs dynamiques Android 12+.
 * Elles sont désactivées par défaut afin de préserver les palettes M3 et ReadYou.
 */
@Composable
fun M3AdaptiveTheme(
    style: M3ThemeStyle = M3ThemeStyle.ReadYou,
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    accentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemColors = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val base = when {
        systemColors && darkTheme -> dynamicDarkColorScheme(context)
        systemColors -> dynamicLightColorScheme(context)
        style == M3ThemeStyle.ReadYou && darkTheme -> ReadYouDarkColors
        style == M3ThemeStyle.ReadYou -> ReadYouLightColors
        darkTheme -> TokenDark
        else -> TokenLight
    }
    val typography = if (style == M3ThemeStyle.ReadYou) ReadYouTypography else M3Typography
    val shapes = if (style == M3ThemeStyle.ReadYou) ReadYouShapes else TokenShapes

    CompositionLocalProvider(LocalM3ThemeStyle provides style) {
        MaterialTheme(
            colorScheme = base.withAccent(accentColor, darkTheme),
            typography = typography,
            shapes = shapes,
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
