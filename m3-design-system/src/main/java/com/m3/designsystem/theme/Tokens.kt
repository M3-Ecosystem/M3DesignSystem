package com.m3.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Palette historique M3. Elle reste inchangée pour préserver l'identité originale.
 */
val TokenLight = lightColorScheme(
    primary = Color(0xFF4F6F9F), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6F5), onPrimaryContainer = Color(0xFF172B47),
    background = Color(0xFFEEEAE1), onBackground = Color(0xFF2E2A24),
    surface = Color(0xFFF6F3EC), onSurface = Color(0xFF2E2A24),
    surfaceVariant = Color(0xFFE4DED2), onSurfaceVariant = Color(0xFF6B655B),
    outline = Color(0xFFDDD8CC), outlineVariant = Color(0xFFE7E1D6)
)

val TokenDark = darkColorScheme(
    primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF10233F),
    primaryContainer = Color(0xFF1E3A5F), onPrimaryContainer = Color(0xFFD6E4FF),
    background = Color(0xFF000000), onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF0E0E10), onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF1C1C1E), onSurfaceVariant = Color(0xFF9AA0A6),
    outline = Color(0xFF26262A), outlineVariant = Color(0xFF1C1C1E)
)

val TokenShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/**
 * Palette ReadYou-inspired, implémentée indépendamment.
 * Les valeurs sont des tokens fixes : aucun accès au moteur RSS ou au code applicatif ReadYou.
 */
val ReadYouLightColors = lightColorScheme(
    primary = Color(0xFF3C6A1C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBBF293),
    onPrimaryContainer = Color(0xFF102000),
    secondary = Color(0xFF56624B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9E7C8),
    onSecondaryContainer = Color(0xFF151F0D),
    tertiary = Color(0xFF38666A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFDFDF5),
    onBackground = Color(0xFF1A1C18),
    surface = Color(0xFFFAFAF2),
    onSurface = Color(0xFF1A1C18),
    surfaceVariant = Color(0xFFE2E4D9),
    onSurfaceVariant = Color(0xFF44483F),
    outline = Color(0xFF74786C),
    outlineVariant = Color(0xFFC4C8BA)
)

val ReadYouDarkColors = darkColorScheme(
    primary = Color(0xFFA0D57A),
    onPrimary = Color(0xFF163800),
    primaryContainer = Color(0xFF255101),
    onPrimaryContainer = Color(0xFFBBF293),
    secondary = Color(0xFFBECCAE),
    onSecondary = Color(0xFF293322),
    secondaryContainer = Color(0xFF3F4A35),
    onSecondaryContainer = Color(0xFFD9E7C8),
    tertiary = Color(0xFFA1CFD2),
    onTertiary = Color(0xFF003739),
    background = Color(0xFF1A1C18),
    onBackground = Color(0xFFE3E3DA),
    surface = Color(0xFF121410),
    onSurface = Color(0xFFE3E3DA),
    surfaceVariant = Color(0xFF42483D),
    onSurfaceVariant = Color(0xFFC4C8BA),
    outline = Color(0xFF8E9385),
    outlineVariant = Color(0xFF42483D)
)

val ReadYouShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object ReadYouShape {
    val card = RoundedCornerShape(24.dp)
    val largeCard = RoundedCornerShape(32.dp)
    val field = RoundedCornerShape(20.dp)
    val pill = RoundedCornerShape(50)
    val topSheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    val bottomSheet = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
}

object Space {
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 20.dp
    val s6 = 24.dp
    val s8 = 32.dp
}

object Alpha {
    const val Faint = 0.4f
    const val Muted = 0.6f
    const val Glass = 0.88f
}
