package com.m3.designsystem.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.m3.designsystem.theme.palette.LocalReadYouAmoled
import com.m3.designsystem.theme.palette.LocalReadYouDarkTheme
import com.m3.designsystem.theme.palette.LocalReadYouThemeIndex
import com.m3.designsystem.theme.palette.ReadYouPalette
import com.m3.designsystem.theme.palette.LocalTonalPalettes
import com.m3.designsystem.theme.palette.TonalPalettes.Companion.toTonalPalettes
import com.m3.designsystem.theme.palette.core.ProvideZcamViewingConditions
import com.m3.designsystem.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper
import com.m3.designsystem.theme.palette.dynamicDarkColorScheme as readYouDarkColorScheme
import com.m3.designsystem.theme.palette.dynamicLightColorScheme as readYouLightColorScheme
import com.m3.designsystem.theme.palette.m3BrandDarkColorScheme
import com.m3.designsystem.theme.palette.m3BrandLightColorScheme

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

/**
 * Identité ReadYou : indépendante de M3OriginalTheme. Palette générée comme dans ReadYou (palettes tonales ZCAM),
 * police Google Sans Flex, MotionScheme expressif.
 *
 * @param themeIndex position de la palette, voir [ReadYouPalette] : 0 M3 (défaut), 1 bleu, 2 rose, 3 violet, 4 jaune, 5 personnalisé, 6 couleurs système (Material You).
 * @param amoled surfaces noires en thème sombre.
 */
@Composable
fun ReadYouTheme(
    darkTheme: Boolean = false,
    accentColor: Color? = null,
    themeIndex: Int = ReadYouPalette.M3,
    amoled: Boolean = false,
    content: @Composable () -> Unit
) = M3AdaptiveTheme(
    style = M3ThemeStyle.ReadYou,
    darkTheme = darkTheme,
    accentColor = accentColor,
    readYouThemeIndex = themeIndex,
    readYouAmoled = amoled,
    content = content
)

/**
 * Point d'entrée avancé. Pour ReadYou, `dynamicColor` est ignoré : c'est `readYouThemeIndex` (6 = système, voir [ReadYouPalette]) qui décide.
 * Pour M3 d'origine, `dynamicColor` active les couleurs dynamiques Android 12+ (désactivées par défaut).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3AdaptiveTheme(
    style: M3ThemeStyle = M3ThemeStyle.ReadYou,
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    accentColor: Color? = null,
    /** Famille de police ReadYou (par défaut Google Sans Flex, fichier repris de ReadYou). */
    readYouFontFamily: FontFamily = GoogleSansFontFamily,
    readYouThemeIndex: Int = ReadYouPalette.M3,
    readYouAmoled: Boolean = false,
    content: @Composable () -> Unit
) {
    if (style == M3ThemeStyle.ReadYou) {
        val wallpaperPalettes = extractTonalPalettesFromUserWallpaper()
        // Même sélection que AppTheme de ReadYou.
        val palettes = if (accentColor != null) {
            accentColor.toTonalPalettes()
        } else {
            // Position inconnue (ex. couleurs système indisponibles) : palette M3.
            wallpaperPalettes[if (readYouThemeIndex in wallpaperPalettes.indices) readYouThemeIndex else ReadYouPalette.M3]
        }
        ProvideZcamViewingConditions {
            CompositionLocalProvider(
                LocalM3ThemeStyle provides style,
                LocalTonalPalettes provides palettes.apply { Preparing() },
                LocalReadYouDarkTheme provides darkTheme,
                LocalReadYouAmoled provides readYouAmoled,
                LocalReadYouThemeIndex provides readYouThemeIndex
            ) {
                MaterialTheme(
                    motionScheme = MotionScheme.expressive(),
                    colorScheme = when {
                        accentColor == null && readYouThemeIndex == ReadYouPalette.M3 ->
                            if (darkTheme) m3BrandDarkColorScheme() else m3BrandLightColorScheme()
                        darkTheme -> readYouDarkColorScheme()
                        else -> readYouLightColorScheme()
                    },
                    typography = readYouTypography(readYouFontFamily),
                    shapes = ReadYouShapes,
                    content = content
                )
            }
        }
        return
    }

    val context = LocalContext.current
    val systemColors = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val base = when {
        systemColors && darkTheme -> dynamicDarkColorScheme(context)
        systemColors -> dynamicLightColorScheme(context)
        darkTheme -> TokenDark
        else -> TokenLight
    }
    CompositionLocalProvider(LocalM3ThemeStyle provides style) {
        MaterialTheme(
            colorScheme = base.withAccent(accentColor, darkTheme),
            typography = M3Typography,
            shapes = TokenShapes,
            motionScheme = MotionScheme.standard(),
            content = content
        )
    }
}

/** Comportement historique de l'accent, conservé tel quel pour M3OriginalTheme. */
private fun ColorScheme.withAccent(accentColor: Color?, darkTheme: Boolean): ColorScheme {
    if (accentColor == null) return this
    val onAccent = if (accentColor.luminance() > 0.5f) Color(0xFF101010) else Color.White
    return copy(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = accentColor.copy(alpha = if (darkTheme) 0.28f else 0.18f),
        onPrimaryContainer = if (darkTheme) Color.White else Color(0xFF172414)
    )
}
