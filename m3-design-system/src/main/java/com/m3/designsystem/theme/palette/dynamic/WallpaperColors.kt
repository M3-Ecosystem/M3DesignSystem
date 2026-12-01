/**
 * Copyright (C) 2021 Kyant0
 *
 * @link https://github.com/Kyant0/MusicYou
 * @author Kyant0
 * @modifier Ashinch
 */

package com.m3.designsystem.theme.palette.dynamic

import android.app.WallpaperManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.m3.designsystem.theme.palette.LocalReadYouCustomPrimaryColor
import com.m3.designsystem.theme.palette.TonalPalettes
import com.m3.designsystem.theme.palette.TonalPalettes.Companion.getSystemTonalPalettes
import com.m3.designsystem.theme.palette.TonalPalettes.Companion.toTonalPalettes
import com.m3.designsystem.theme.palette.safeHexToColor

object PresetColor {

    val blue = Color(0xFF80BBFF)
    val pink = Color(0xFFFFD8E4)
    val purple = Color(0xFF62539f)
    val yellow = Color(0xFFE9B666)
}

@Composable
@Stable
fun extractTonalPalettesFromUserWallpaper(): List<TonalPalettes> {
    val context = LocalContext.current
    val customPrimaryColor = LocalReadYouCustomPrimaryColor.current

    val preset = mutableListOf(
        TonalPalettes.m3BrandPalettes(),
        PresetColor.blue.toTonalPalettes(),
        PresetColor.pink.toTonalPalettes(),
        PresetColor.purple.toTonalPalettes(),
        PresetColor.yellow.toTonalPalettes(),
        customPrimaryColor.safeHexToColor().toTonalPalettes()
    )

    val inEditMode = LocalView.current.isInEditMode

    // Couleurs système (Material You, Android 12+) : toujours proposées, même si le téléphone ne renvoie pas les
    // couleurs du fond d'écran (cas où l'entrée « Material You » manquait). C'est la position SYSTEM de [ReadYouPalette].
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !inEditMode) {
        preset.add(context.getSystemTonalPalettes())
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && !inEditMode) {
        val colors = WallpaperManager.getInstance(context)
            .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        val primary = colors?.primaryColor?.toArgb()
        val secondary = colors?.secondaryColor?.toArgb()
        val tertiary = colors?.tertiaryColor?.toArgb()
        // Avant Android 12 : la palette « fond d'écran » prend la place de la palette système.
        if (primary != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            preset.add(Color(primary).toTonalPalettes())
        }
        if (secondary != null) preset.add(Color(secondary).toTonalPalettes())
        if (tertiary != null) preset.add(Color(tertiary).toTonalPalettes())
    }
    return preset
}
