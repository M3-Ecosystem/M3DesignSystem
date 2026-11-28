package com.m3.designsystem.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Typographie historique, inchangée. */
val M3Typography = Typography()

private fun TextStyle.fam(f: FontFamily) = copy(fontFamily = f)

/**
 * Typographie ReadYou : échelle M3 par défaut (comme SystemTypography de ReadYou), famille injectable,
 * et bodySmallEmphasized propre à ReadYou (11 sp, gras, 0,5 sp, interligne 16 sp).
 * Famille par défaut : Google Sans Flex, comme ReadYou (fichier de police repris de son dépôt).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun readYouTypography(fontFamily: FontFamily = GoogleSansFontFamily): Typography {
    val b = Typography()
    return b.copy(
        displayLarge = b.displayLarge.fam(fontFamily),
        displayMedium = b.displayMedium.fam(fontFamily),
        displaySmall = b.displaySmall.fam(fontFamily),
        headlineLarge = b.headlineLarge.fam(fontFamily),
        headlineMedium = b.headlineMedium.fam(fontFamily),
        headlineSmall = b.headlineSmall.fam(fontFamily),
        titleLarge = b.titleLarge.fam(fontFamily),
        titleMedium = b.titleMedium.fam(fontFamily),
        titleSmall = b.titleSmall.fam(fontFamily),
        bodyLarge = b.bodyLarge.fam(fontFamily),
        bodyMedium = b.bodyMedium.fam(fontFamily),
        bodySmall = b.bodySmall.fam(fontFamily),
        labelLarge = b.labelLarge.fam(fontFamily),
        labelMedium = b.labelMedium.fam(fontFamily),
        labelSmall = b.labelSmall.fam(fontFamily),
        displayLargeEmphasized = b.displayLargeEmphasized.fam(fontFamily),
        displayMediumEmphasized = b.displayMediumEmphasized.fam(fontFamily),
        displaySmallEmphasized = b.displaySmallEmphasized.fam(fontFamily),
        headlineLargeEmphasized = b.headlineLargeEmphasized.fam(fontFamily),
        headlineMediumEmphasized = b.headlineMediumEmphasized.fam(fontFamily),
        headlineSmallEmphasized = b.headlineSmallEmphasized.fam(fontFamily),
        titleLargeEmphasized = b.titleLargeEmphasized.fam(fontFamily),
        titleMediumEmphasized = b.titleMediumEmphasized.fam(fontFamily),
        titleSmallEmphasized = b.titleSmallEmphasized.fam(fontFamily),
        bodyLargeEmphasized = b.bodyLargeEmphasized.fam(fontFamily),
        bodyMediumEmphasized = b.bodyMediumEmphasized.fam(fontFamily),
        bodySmallEmphasized = b.bodySmallEmphasized.copy(
            fontFamily = fontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            lineHeight = 16.sp
        ),
        labelLargeEmphasized = b.labelLargeEmphasized.fam(fontFamily),
        labelMediumEmphasized = b.labelMediumEmphasized.fam(fontFamily),
        labelSmallEmphasized = b.labelSmallEmphasized.fam(fontFamily)
    )
}

/** Compatibilité : typographie ReadYou avec la police système. */
val ReadYouTypography: Typography get() = readYouTypography()
