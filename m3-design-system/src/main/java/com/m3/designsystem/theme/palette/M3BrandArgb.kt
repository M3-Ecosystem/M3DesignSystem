package com.m3.designsystem.theme.palette

/**
 * Valeurs ARGB brutes de la palette « M3 » (sauge, crème, marine, indigo, vert), sans aucune dépendance à Compose :
 * c'est la source unique des couleurs, utilisée par [m3BrandLightColorScheme] / [m3BrandDarkColorScheme] et vérifiée par
 * `M3BrandContrastTest` (contrastes texte/fond, clair et sombre).
 */
internal class M3BrandRoles(
    val primary: Long,
    val onPrimary: Long,
    val primaryContainer: Long,
    val onPrimaryContainer: Long,
    val inversePrimary: Long,
    val secondary: Long,
    val onSecondary: Long,
    val secondaryContainer: Long,
    val onSecondaryContainer: Long,
    val tertiary: Long,
    val onTertiary: Long,
    val tertiaryContainer: Long,
    val onTertiaryContainer: Long,
    val background: Long,
    val onBackground: Long,
    val surface: Long,
    val onSurface: Long,
    val surfaceVariant: Long,
    val onSurfaceVariant: Long,
    val surfaceTint: Long,
    val inverseSurface: Long,
    val inverseOnSurface: Long,
    val outline: Long,
    val outlineVariant: Long,
    val surfaceBright: Long,
    val surfaceDim: Long,
    val surfaceContainerLowest: Long,
    val surfaceContainerLow: Long,
    val surfaceContainer: Long,
    val surfaceContainerHigh: Long,
    val surfaceContainerHighest: Long
)

internal object M3BrandArgb {
    // Couleurs relevées sur l'icône officielle de la famille d'applications M3.
    const val SAGE = 0xFFB2C3B0L
    const val CREAM = 0xFFEBE8D5L
    const val NAVY = 0xFF22304CL
    const val INDIGO = 0xFF5151E6L
    /** Vert d'accent (point de M3Notes, 2FA, Gallery, Reader…). */
    const val GREEN = 0xFF6CDC84L

    val light = M3BrandRoles(
        primary = NAVY,
        onPrimary = 0xFFFFFFFFL,
        primaryContainer = 0xFFDAE2FDL,
        onPrimaryContainer = NAVY,
        inversePrimary = 0xFFB0C6FFL,
        secondary = 0xFF625F45L,
        onSecondary = 0xFFFFFFFFL,
        secondaryContainer = CREAM,
        onSecondaryContainer = NAVY,
        tertiary = INDIGO,
        onTertiary = 0xFFFFFFFFL,
        tertiaryContainer = INDIGO,
        onTertiaryContainer = 0xFFFFFFFFL,
        background = 0xFFEFF5EFL,
        onBackground = 0xFF1A1C19L,
        surface = 0xFFEFF5EFL,
        onSurface = 0xFF1A1C19L,
        surfaceVariant = 0xFFD0DACFL,
        onSurfaceVariant = 0xFF3D443CL,
        surfaceTint = NAVY,
        inverseSurface = 0xFF2E312EL,
        inverseOnSurface = 0xFFEEF2EEL,
        outline = 0xFF596058L,
        outlineVariant = 0xFFA4AEA3L,
        surfaceBright = 0xFFF3F8F3L,
        surfaceDim = 0xFFD5DCD4L,
        surfaceContainerLowest = 0xFFFFFFFFL,
        surfaceContainerLow = 0xFFECF2ECL,
        surfaceContainer = 0xFFE6EDE5L,
        surfaceContainerHigh = SAGE,
        surfaceContainerHighest = 0xFFD2DDD0L
    )

    val dark = M3BrandRoles(
        primary = SAGE,
        onPrimary = NAVY,
        primaryContainer = NAVY,
        onPrimaryContainer = 0xFFDAE2FDL,
        inversePrimary = NAVY,
        secondary = CREAM,
        onSecondary = NAVY,
        secondaryContainer = CREAM,
        onSecondaryContainer = NAVY,
        tertiary = 0xFFCBBEFEL,
        onTertiary = 0xFF252671L,
        tertiaryContainer = INDIGO,
        onTertiaryContainer = 0xFFFFFFFFL,
        background = 0xFF161815L,
        onBackground = 0xFFE0E3DFL,
        surface = 0xFF161815L,
        onSurface = 0xFFE0E3DFL,
        surfaceVariant = 0xFF424842L,
        onSurfaceVariant = 0xFFC1C8C0L,
        surfaceTint = SAGE,
        inverseSurface = 0xFFE0E3DFL,
        inverseOnSurface = 0xFF2E312EL,
        outline = 0xFF8C928BL,
        outlineVariant = 0xFF424842L,
        surfaceBright = 0xFF373A36L,
        surfaceDim = 0xFF161815L,
        surfaceContainerLowest = 0xFF0F120FL,
        surfaceContainerLow = 0xFF1A1C19L,
        surfaceContainer = 0xFF1E201DL,
        surfaceContainerHigh = 0xFF282B27L,
        surfaceContainerHighest = 0xFF323632L
    )
}
