package com.m3.designsystem.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper

/**
 * Réglages d'apparence communs à toutes les applications M3 : mode clair/sombre et palette de couleurs.
 *
 * Trois présentations du même contenu :
 * - [M3AppearanceSettingsContent] : le contenu seul (sélecteur Auto / Clair / Sombre, puis pastilles de palettes nommées) ;
 * - [M3AppearanceSettingsCard] : dans une carte, à placer dans la page (portrait) ;
 * - [M3AppearanceSettingsSheet] : dans une feuille « Réglages » (paysage, écrans bas).
 *
 * Le choix est mémorisé par `M3AppearanceStore`, et [m3IsDark] donne le mode effectif à passer à `M3AdaptiveTheme`.
 */
object M3DarkChoice {
    /** Suit le mode du téléphone. */
    const val SYSTEM = "system"
    const val LIGHT = "light"
    const val DARK = "dark"
}

/** Vrai si le thème sombre est actif pour ce choix (« Auto » suit le téléphone). */
@Composable
fun m3IsDark(darkChoice: String): Boolean = when (darkChoice) {
    M3DarkChoice.LIGHT -> false
    M3DarkChoice.DARK -> true
    else -> isSystemInDarkTheme()
}

/** Mode clair/sombre et palette : le contenu, sans conteneur. */
@Composable
fun ColumnScope.M3AppearanceSettingsContent(
    darkChoice: String,
    onDarkChoiceChange: (String) -> Unit,
    themeIndex: Int,
    onThemeIndexChange: (Int) -> Unit
) {
    M3SegmentedButton(
        options = listOf(
            M3SegmentOption("Auto", M3DarkChoice.SYSTEM),
            M3SegmentOption("Clair", M3DarkChoice.LIGHT),
            M3SegmentOption("Sombre", M3DarkChoice.DARK)
        ),
        selectedValue = darkChoice,
        onSelectionChange = onDarkChoiceChange,
        modifier = Modifier.fillMaxWidth()
    )
    M3PalettePicker(
        palettes = extractTonalPalettesFromUserWallpaper(),
        selectedIndex = themeIndex,
        onSelected = onThemeIndexChange
    )
}

/** Les réglages dans une carte, à placer dans la page. */
@Composable
fun M3AppearanceSettingsCard(
    darkChoice: String,
    onDarkChoiceChange: (String) -> Unit,
    themeIndex: Int,
    onThemeIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    M3Card(modifier) {
        M3AppearanceSettingsContent(darkChoice, onDarkChoiceChange, themeIndex, onThemeIndexChange)
    }
}

/** Les réglages dans une feuille « Réglages » : à utiliser quand la hauteur manque (paysage). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3AppearanceSettingsSheet(
    darkChoice: String,
    onDarkChoiceChange: (String) -> Unit,
    themeIndex: Int,
    onThemeIndexChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    M3ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Réglages", style = MaterialTheme.typography.titleLarge)
            M3AppearanceSettingsContent(darkChoice, onDarkChoiceChange, themeIndex, onThemeIndexChange)
        }
    }
}
