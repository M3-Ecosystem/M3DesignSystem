package com.m3.designsystem.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.m3.designsystem.components.M3AnimatedVisibility
import com.m3.designsystem.components.M3Banner
import com.m3.designsystem.components.M3Button
import com.m3.designsystem.components.M3Card
import com.m3.designsystem.components.M3DropdownMenu
import com.m3.designsystem.components.M3ExpandableCard
import com.m3.designsystem.components.M3ModalBottomSheet
import com.m3.designsystem.components.M3NavigationBar
import com.m3.designsystem.components.M3NavigationItem
import com.m3.designsystem.components.M3SegmentOption
import com.m3.designsystem.components.M3SegmentedButton
import com.m3.designsystem.components.M3SelectionChip
import com.m3.designsystem.components.M3Surface
import com.m3.designsystem.components.M3SurfaceStyle
import com.m3.designsystem.components.M3TextField
import com.m3.designsystem.components.M3TopBar
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.M3AdaptiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var useReadYou by remember { mutableStateOf(true) }
            var forceDark by remember { mutableStateOf<Boolean?>(null) }
            var dynamicColors by remember { mutableStateOf(false) }
            val dark = forceDark ?: isSystemInDarkTheme()

            M3AdaptiveTheme(
                style = if (useReadYou) M3ThemeStyle.ReadYou else M3ThemeStyle.Original,
                darkTheme = dark,
                dynamicColor = dynamicColors
            ) {
                DemoScreen(
                    useReadYou = useReadYou,
                    onThemeChange = { useReadYou = it },
                    dark = dark,
                    onDarkChange = { forceDark = it },
                    dynamicColors = dynamicColors,
                    onDynamicColorsChange = { dynamicColors = it }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoScreen(
    useReadYou: Boolean,
    onThemeChange: (Boolean) -> Unit,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    dynamicColors: Boolean,
    onDynamicColorsChange: (Boolean) -> Unit
) {
    var note by remember { mutableStateOf("") }
    var count by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var sheetVisible by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var selectedDestination by remember { mutableIntStateOf(0) }
    var selectedDensity by remember { mutableStateOf("confortable") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        M3TopBar(title = if (useReadYou) "ReadYou Theme" else "M3 Original Theme")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            M3SelectionChip("ReadYou", useReadYou, { onThemeChange(true) })
            M3SelectionChip("M3 Original", !useReadYou, { onThemeChange(false) })
        }

        M3Card(modifier = Modifier.fillMaxWidth()) {
            Text("Deux identités, zéro mélange", style = MaterialTheme.typography.titleLarge)
            Text("Les composants partagés héritent uniquement du thème sélectionné.")
        }

        M3Banner {
            Text("Aperçu des couleurs et des surfaces", style = MaterialTheme.typography.titleMedium)
            Text("Les accents, les formes et les contrastes suivent le thème actif.")
        }

        M3Surface(style = M3SurfaceStyle.Elevated, modifier = Modifier.fillMaxWidth()) {
            Text("Surface élevée", style = MaterialTheme.typography.titleMedium)
            Text("Élévation et forme adaptées à l'identité active.")
        }

        M3SegmentedButton(
            options = listOf(
                M3SegmentOption("Confortable", "confortable"),
                M3SegmentOption("Compact", "compact")
            ),
            selectedValue = selectedDensity,
            onSelectionChange = { selectedDensity = it },
            modifier = Modifier.fillMaxWidth()
        )

        M3TextField(
            value = note,
            onValueChange = { note = it },
            label = "Écrire une note",
            modifier = Modifier.fillMaxWidth()
        )

        M3Button(
            text = "Action de démonstration ($count)",
            onClick = { count++ },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                M3Button(text = "Ouvrir le menu", onClick = { menuExpanded = true })
                M3DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Modifier") },
                        onClick = { menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Partager") },
                        onClick = { menuExpanded = false }
                    )
                }
            }
            M3Button(text = "Ouvrir la feuille", onClick = { sheetVisible = true })
        }

        M3SelectionChip(
            label = "Élément sélectionné",
            selected = selected,
            onClick = { selected = !selected }
        )

        M3ExpandableCard(
            title = "Composant animé",
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            Text("Le contenu apparaît avec une transition verticale et une animation de taille.")
            Text("La durée et la courbe suivent le thème actif.")
        }

        M3AnimatedVisibility(visible = expanded) {
            Text("Transition indépendante réutilisable dans les écrans M3.")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Thème sombre")
            Switch(checked = dark, onCheckedChange = onDarkChange)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Couleurs système Android 12+")
            Switch(checked = dynamicColors, onCheckedChange = onDynamicColorsChange)
        }

        M3NavigationBar(
            items = listOf(
                M3NavigationItem("Accueil", Icons.Default.Home),
                M3NavigationItem("Enregistrés", Icons.Outlined.BookmarkBorder),
                M3NavigationItem("Réglages", Icons.Default.Settings)
            ),
            selectedIndex = selectedDestination,
            onItemSelected = { selectedDestination = it }
        )
    }

    if (sheetVisible) {
        M3ModalBottomSheet(
            onDismissRequest = { sheetVisible = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Feuille modale M3", style = MaterialTheme.typography.titleLarge)
                Text("Le contenu et l'état restent contrôlés par l'application hôte.")
                M3Button(
                    text = "Fermer",
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            sheetVisible = false
                        }
                    }
                )
            }
        }
    }
}
