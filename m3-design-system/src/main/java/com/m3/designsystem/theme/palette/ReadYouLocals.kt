package com.m3.designsystem.theme.palette

import androidx.compose.runtime.staticCompositionLocalOf

/** Remplace LocalDarkTheme de ReadYou : vrai quand le thème sombre est actif. */
val LocalReadYouDarkTheme = staticCompositionLocalOf { false }

/** Remplace LocalAmoledDarkTheme de ReadYou : surfaces noires en thème sombre. */
val LocalReadYouAmoled = staticCompositionLocalOf { false }

/** Remplace LocalCustomPrimaryColor de ReadYou : vert du Figma ReadYou par défaut (3C6A1C), palette personnalisée (index 4). */
val LocalReadYouCustomPrimaryColor = staticCompositionLocalOf { "3C6A1C" }

/** Remplace LocalThemeIndex de ReadYou : 0 bleu, 1 rose, 2 violet, 3 jaune, 4 personnalisé, 5 fond d'écran/système. */
val LocalReadYouThemeIndex = staticCompositionLocalOf { 5 }
