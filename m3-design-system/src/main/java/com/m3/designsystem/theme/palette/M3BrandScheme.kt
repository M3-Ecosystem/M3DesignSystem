package com.m3.designsystem.theme.palette

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Jeux de couleurs fixes de la palette « M3 » (sauge, crème, marine, indigo, vert, relevés sur les icônes de la famille).
 *
 * Ils ne passent volontairement pas par le calcul ZCAM des palettes tonales : les valeurs sont écrites en dur,
 * donc identiques quel que soit le moment où le thème est construit. Contrastes (WCAG) vérifiés hors application.
 *
 * Clair : fond sauge très pâle, touches de chiffres et pastilles en sauge, panneaux en sauge claire.
 * Sombre : surfaces sombres teintées de sauge, sauge comme couleur primaire.
 * Le vert d'accent n'est pas un rôle Material : il sert à la touche « = » (voir Pad.kt de la calculatrice).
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
    background = Color(0xFFEFF5EF),
    onBackground = Color(0xFF1A1C19),
    surface = Color(0xFFEFF5EF),
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFD0DACF),
    onSurfaceVariant = Color(0xFF3D443C),
    surfaceTint = M3BrandColors.navy,
    inverseSurface = Color(0xFF2E312E),
    inverseOnSurface = Color(0xFFEEF2EE),
    outline = Color(0xFF596058),
    outlineVariant = Color(0xFFA4AEA3),
    surfaceBright = Color(0xFFF3F8F3),
    surfaceDim = Color(0xFFD5DCD4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF2EC),
    surfaceContainer = Color(0xFFE6EDE5),
    surfaceContainerHigh = M3BrandColors.sage,
    surfaceContainerHighest = Color(0xFFD2DDD0)
)

fun m3BrandDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = M3BrandColors.sage,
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
    surfaceTint = M3BrandColors.sage,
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
