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
val ReadYouShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object ReadYouShape {
    val card = RoundedCornerShape(24.dp)
    val largeCard = RoundedCornerShape(32.dp)
    val field = RoundedCornerShape(20.dp)
    val pill = RoundedCornerShape(50)
    /** Feuille modale ReadYou : 28 dp en haut (BottomDrawer). */
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
