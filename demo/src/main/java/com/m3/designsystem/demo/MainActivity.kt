package com.m3.designsystem.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Settings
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
import com.m3.designsystem.components.M3ArticleItem
import com.m3.designsystem.components.M3BlockRadioGroup
import com.m3.designsystem.components.M3DateFilterRow
import com.m3.designsystem.components.M3Dialog
import com.m3.designsystem.components.M3ExtendedFab
import com.m3.designsystem.components.M3FeedItem
import com.m3.designsystem.components.M3FilterBar
import com.m3.designsystem.components.M3FilterItem
import com.m3.designsystem.components.M3LargeTopBar
import com.m3.designsystem.components.M3PalettePicker
import com.m3.designsystem.components.M3RadioDialog
import com.m3.designsystem.components.M3SearchField
import com.m3.designsystem.components.M3SectionHeader
import com.m3.designsystem.components.M3SelectableCard
import com.m3.designsystem.components.M3SettingItem
import com.m3.designsystem.components.M3Switch
import com.m3.designsystem.components.M3SwitchSettingItem
import com.m3.designsystem.components.M3Tips
import com.m3.designsystem.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper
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
            var themeIndex by remember { mutableIntStateOf(com.m3.designsystem.theme.palette.ReadYouPalette.M3) }
            val dark = forceDark ?: isSystemInDarkTheme()

            M3AdaptiveTheme(
                style = if (useReadYou) M3ThemeStyle.ReadYou else M3ThemeStyle.Original,
                darkTheme = dark,
                dynamicColor = dynamicColors,
                readYouThemeIndex = themeIndex
            ) {
                DemoScreen(
                    useReadYou = useReadYou,
                    onThemeChange = { useReadYou = it },
                    dark = dark,
                    onDarkChange = { forceDark = it },
                    dynamicColors = dynamicColors,
                    onDynamicColorsChange = { dynamicColors = it },
                    themeIndex = themeIndex,
                    onThemeIndexChange = { themeIndex = it }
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
    onDynamicColorsChange: (Boolean) -> Unit,
    themeIndex: Int,
    onThemeIndexChange: (Int) -> Unit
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
    var query by remember { mutableStateOf("") }
    var filterIndex by remember { mutableIntStateOf(0) }
    var subscribeDialog by remember { mutableStateOf(false) }
    var fontDialog by remember { mutableStateOf(false) }
    var fontIndex by remember { mutableIntStateOf(0) }
    var blockIndex by remember { mutableIntStateOf(0) }
    var styleCard by remember { mutableIntStateOf(0) }
    var switchSetting by remember { mutableStateOf(true) }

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

        if (useReadYou) {
            M3SectionHeader("Palette (ReadYou)")
            M3PalettePicker(
                palettes = extractTonalPalettesFromUserWallpaper(),
                selectedIndex = themeIndex,
                onSelected = onThemeIndexChange
            )

            M3SectionHeader("Composants issus de l'application")
            M3SearchField(value = query, onValueChange = { query = it }, placeholder = "Rechercher", onClear = { query = "" })
            M3DateFilterRow(
                options = listOf("7j", "3j", "1j"),
                actionLabel = "Tout marquer comme lu",
                onOptionClick = {},
                onActionClick = {}
            )
            M3Banner(title = "Non lus", desc = "286 éléments non lus", icon = Icons.Outlined.Circle)
            M3FeedItem(name = "Frandroid", count = 27, onClick = {})
            M3ArticleItem(
                feedName = "Android — Frandroid",
                title = "Un titre d'article assez long pour tenir sur deux lignes dans la liste",
                time = "18:32",
                description = "Une courte description de l'article qui suit le style de ReadYou.",
                isStarred = true,
                thumbnail = {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.tertiaryContainer))
                }
            )
            M3SettingItem(title = "Comptes", description = "Local, services, auto-hébergés", icon = { androidx.compose.material3.Icon(Icons.Default.Settings, null) }, onClick = {})
            M3SwitchSettingItem(title = "Thème sombre", description = if (switchSetting) "Activé" else "Désactivé", checked = switchSetting, onCheckedChange = { switchSetting = it }, onClick = {})
            M3Switch(checked = switchSetting, onCheckedChange = { switchSetting = it })
            M3BlockRadioGroup(options = listOf("Couleurs du fond d'écran", "Couleurs de base"), selectedIndex = blockIndex, onSelected = { blockIndex = it })
            M3SelectableCard(selected = styleCard == 0, onClick = { styleCard = if (styleCard == 0) 1 else 0 }, modifier = Modifier.fillMaxWidth()) {
                Text("Carte de style")
            }
            M3Tips(text = "Avant de continuer, vous devez accepter les conditions.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                M3Button(text = "Dialogue", onClick = { subscribeDialog = true })
                M3Button(text = "Choix", onClick = { fontDialog = true })
            }
            M3ExtendedFab(text = "Accepter", onClick = {})
            M3FilterBar(
                items = listOf(
                    M3FilterItem("Favoris", Icons.Outlined.StarBorder, Icons.Default.Star),
                    M3FilterItem("Non lus", Icons.Outlined.Circle, Icons.Default.Circle),
                    M3FilterItem("Tous", Icons.Outlined.Menu, Icons.Default.Menu)
                ),
                selectedIndex = filterIndex,
                onItemSelected = { filterIndex = it }
            )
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

    if (subscribeDialog) {
        M3Dialog(
            title = "S'abonner",
            message = "Saisissez l'adresse d'un flux ou d'un site.",
            confirmText = "Rechercher",
            dismissText = "Annuler",
            onConfirm = { subscribeDialog = false },
            onDismiss = { subscribeDialog = false },
            icon = { androidx.compose.material3.Icon(Icons.Default.Settings, null) }
        )
    }
    if (fontDialog) {
        M3RadioDialog(
            title = "Polices de base",
            options = listOf("Google Sans Flex", "Système", "Polices externes"),
            selectedIndex = fontIndex,
            onSelected = { fontIndex = it },
            onDismiss = { fontDialog = false }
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
