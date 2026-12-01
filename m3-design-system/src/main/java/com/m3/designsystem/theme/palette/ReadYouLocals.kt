package com.m3.designsystem.theme.palette

import androidx.compose.runtime.staticCompositionLocalOf

/** Remplace LocalDarkTheme de ReadYou : vrai quand le thème sombre est actif. */
val LocalReadYouDarkTheme = staticCompositionLocalOf { false }

/** Remplace LocalAmoledDarkTheme de ReadYou : surfaces noires en thème sombre. */
val LocalReadYouAmoled = staticCompositionLocalOf { false }

/** Remplace LocalCustomPrimaryColor de ReadYou : vert du Figma ReadYou par défaut (3C6A1C), palette personnalisée (ReadYouPalette.CUSTOM). */
val LocalReadYouCustomPrimaryColor = staticCompositionLocalOf { "3C6A1C" }

/** Positions des palettes dans la liste renvoyée par `extractTonalPalettesFromUserWallpaper()`. */
object ReadYouPalette {
    const val M3 = 0
    const val BLUE = 1
    const val PINK = 2
    const val PURPLE = 3
    const val YELLOW = 4
    const val CUSTOM = 5
    /** Couleurs du système (Material You, Android 12+) ; sur les versions plus anciennes, couleur du fond d'écran. */
    const val SYSTEM = 6

    /** Nom affiché pour la palette à la position [index]. */
    fun label(index: Int): String = when (index) {
        M3 -> "M3"
        BLUE -> "Bleu"
        PINK -> "Rose"
        PURPLE -> "Violet"
        YELLOW -> "Jaune"
        CUSTOM -> "Perso"
        SYSTEM -> if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) "Material You" else "Fond d'écran"
        else -> "Fond d'écran ${index - SYSTEM}"
    }
}

/** Palette active (position dans la liste) : la palette M3 par défaut. */
val LocalReadYouThemeIndex = staticCompositionLocalOf { ReadYouPalette.M3 }
