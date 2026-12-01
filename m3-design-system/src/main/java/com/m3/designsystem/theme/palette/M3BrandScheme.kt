package com.m3.designsystem.theme.palette

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Jeux de couleurs fixes de la palette « M3 » (sauge, marine, crème, indigo, relevés sur les icônes de la famille).
 *
 * Ils ne passent volontairement pas par le calcul ZCAM des palettes tonales : les valeurs sont écrites en dur,
 * donc identiques quel que soit le moment où le thème est construit. Contrastes (WCAG) vérifiés hors application :
 * texte/fond >= 7 pour les surfaces, >= 5,7 pour les touches ; seule la bordure `outline` sur surface descend à 4,3 en clair.
 *
 * Les rôles non listés (erreur, scrim, couleurs « fixed ») gardent les valeurs de base de Material 3.
 */
fun m3BrandLightColorScheme(): ColorScheme = lightColorScheme(
    primary = M3BrandColors.navy,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDAE2FD),
    onPrimaryContainer = M3BrandColors.navy,
    inversePrimary = Color(0xFFB0C6FF),
    secondary = Color(0xFF625F45),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = M3BrandColors.cream,
    onSecondaryContainer = M3BrandColors.navy,
    tertiary = M3BrandColors.indigo,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = M3BrandColors.indigo,
    onTertiaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFFF6FBF5),
    onBackground = Color(0xFF1A1C19),
    surface = Color(0xFFF6FBF5),
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFDDE4DC),
    onSurfaceVariant = Color(0xFF424842),
    surfaceTint = M3BrandColors.navy,
    inverseSurface = Color(0xFF2E312E),
    inverseOnSurface = Color(0xFFEEF2EE),
    outline = Color(0xFF727971),
    outlineVariant = Color(0xFFC1C8C0),
    surfaceBright = Color(0xFFF6FBF5),
    surfaceDim = Color(0xFFD6DBD6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5F0),
    surfaceContainer = Color(0xFFEAEFEA),
    surfaceContainerHigh = Color(0xFFE4E9E4),
    surfaceContainerHighest = Color(0xFFDEE4DE)
)

fun m3BrandDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFFB0C6FF),
    onPrimary = M3BrandColors.navy,
    primaryContainer = M3BrandColors.navy,
    onPrimaryContainer = Color(0xFFDAE2FD),
    inversePrimary = M3BrandColors.navy,
    secondary = M3BrandColors.cream,
    onSecondary = M3BrandColors.navy,
    secondaryContainer = M3BrandColors.cream,
    onSecondaryContainer = M3BrandColors.navy,
    tertiary = Color(0xFFCBBEFE),
    onTertiary = Color(0xFF252671),
    tertiaryContainer = M3BrandColors.indigo,
    onTertiaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFF161815),
    onBackground = Color(0xFFE0E3DF),
    surface = Color(0xFF161815),
    onSurface = Color(0xFFE0E3DF),
    surfaceVariant = Color(0xFF424842),
    onSurfaceVariant = Color(0xFFC1C8C0),
    surfaceTint = Color(0xFFB0C6FF),
    inverseSurface = Color(0xFFE0E3DF),
    inverseOnSurface = Color(0xFF2E312E),
    outline = Color(0xFF8C928B),
    outlineVariant = Color(0xFF424842),
    surfaceBright = Color(0xFF373A36),
    surfaceDim = Color(0xFF161815),
    surfaceContainerLowest = Color(0xFF0F120F),
    surfaceContainerLow = Color(0xFF1A1C19),
    surfaceContainer = Color(0xFF1E201D),
    surfaceContainerHigh = Color(0xFF282B27),
    surfaceContainerHighest = Color(0xFF323632)
)
