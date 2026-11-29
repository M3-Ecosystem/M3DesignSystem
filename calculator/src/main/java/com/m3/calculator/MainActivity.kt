package com.m3.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3.designsystem.components.M3AnimatedVisibility
import com.m3.designsystem.components.M3Button
import com.m3.designsystem.components.M3Card
import com.m3.designsystem.components.M3ModalBottomSheet
import com.m3.designsystem.components.M3PalettePicker
import com.m3.designsystem.components.M3SegmentOption
import com.m3.designsystem.components.M3SegmentedButton
import com.m3.designsystem.components.M3TopBar
import com.m3.designsystem.theme.M3AdaptiveTheme
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper

private const val MAX_HISTORY = 100

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = HistoryStore(applicationContext)
        setContent {
            var identity by rememberSaveable { mutableStateOf("readyou") }
            var darkChoice by rememberSaveable { mutableStateOf("system") }
            var themeIndex by rememberSaveable { mutableStateOf(5) }
            var model by rememberSaveable(stateSaver = ModelSaver) { mutableStateOf(CalcModel()) }
            val history = remember { mutableStateListOf<HistoryEntry>().also { it.addAll(store.load()) } }

            val dark = when (darkChoice) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            // Les icônes des barres système suivent le thème choisi dans l'application, pas celui du système.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { dark }
                )
                onDispose { }
            }

            M3AdaptiveTheme(
                style = if (identity == "readyou") M3ThemeStyle.ReadYou else M3ThemeStyle.Original,
                darkTheme = dark,
                readYouThemeIndex = themeIndex
            ) {
                CalculatorScreen(
                    model = model,
                    history = history,
                    onKey = { key ->
                        val before = model
                        val after = before.press(key)
                        if (key == Key.Equals && after.evaluated && !after.error) {
                            val shown = before.expression.trimEnd { CalculatorEngine.isOperator(it) }
                            if (shown != after.expression) {
                                history.add(0, HistoryEntry(shown, after.expression))
                                while (history.size > MAX_HISTORY) history.removeAt(history.lastIndex)
                                store.save(history)
                            }
                        }
                        model = after
                    },
                    onPickHistory = { entry ->
                        model = CalcModel(entry.result, evaluated = true, degrees = model.degrees)
                    },
                    onClearHistory = {
                        history.clear()
                        store.save(history)
                    },
                    onCopy = { text ->
                        val clipboard = getSystemService(ClipboardManager::class.java)
                        clipboard.setPrimaryClip(ClipData.newPlainText("Résultat", text))
                        Toast.makeText(this@MainActivity, "Copié : $text", Toast.LENGTH_SHORT).show()
                    },
                    identity = identity,
                    onIdentityChange = { identity = it },
                    darkChoice = darkChoice,
                    onDarkChoiceChange = { darkChoice = it },
                    themeIndex = themeIndex,
                    onThemeIndexChange = { themeIndex = it }
                )
            }
        }
    }
}

private val ModelSaver = listSaver<CalcModel, Any>(
    save = { listOf(it.expression, it.evaluated, it.error, it.degrees) },
    restore = { CalcModel(it[0] as String, it[1] as Boolean, it[2] as Boolean, it[3] as Boolean) }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreen(
    model: CalcModel,
    history: List<HistoryEntry>,
    onKey: (Key) -> Unit,
    onPickHistory: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onCopy: (String) -> Unit,
    identity: String,
    onIdentityChange: (String) -> Unit,
    darkChoice: String,
    onDarkChoiceChange: (String) -> Unit,
    themeIndex: Int,
    onThemeIndexChange: (Int) -> Unit
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var showScientific by rememberSaveable { mutableStateOf(false) }

    // Même couleur que la barre supérieure : plus de bande de teinte différente.
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val landscape = maxWidth > maxHeight
            val twoPane = maxWidth >= 600.dp || landscape
            Column(Modifier.fillMaxSize()) {
                M3TopBar(
                    title = "Calculatrice",
                    actions = {
                        IconButton(onClick = { showHistory = true }) {
                            Icon(Icons.Default.History, contentDescription = "Historique")
                        }
                        IconButton(onClick = { showScientific = !showScientific }) {
                            Icon(
                                Icons.Default.Functions,
                                contentDescription = if (showScientific) "Masquer les fonctions scientifiques" else "Afficher les fonctions scientifiques"
                            )
                        }
                        IconButton(onClick = { showSettings = !showSettings }) {
                            Icon(Icons.Default.Settings, contentDescription = "Réglages")
                        }
                    }
                )
                M3AnimatedVisibility(visible = showSettings) {
                    M3Card(Modifier.padding(horizontal = 16.dp)) {
                        M3SegmentedButton(
                            options = listOf(M3SegmentOption("ReadYou", "readyou"), M3SegmentOption("M3 Original", "original")),
                            selectedValue = identity,
                            onSelectionChange = onIdentityChange,
                            modifier = Modifier.fillMaxWidth()
                        )
                        M3SegmentedButton(
                            options = listOf(
                                M3SegmentOption("Système", "system"),
                                M3SegmentOption("Clair", "light"),
                                M3SegmentOption("Sombre", "dark")
                            ),
                            selectedValue = darkChoice,
                            onSelectionChange = onDarkChoiceChange,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (identity == "readyou") {
                            M3PalettePicker(
                                palettes = extractTonalPalettesFromUserWallpaper(),
                                selectedIndex = themeIndex,
                                onSelected = onThemeIndexChange
                            )
                        }
                    }
                }
                when {
                    twoPane -> Row(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Display(model, onCopy, Modifier.weight(1f).fillMaxHeight())
                        if (showScientific) {
                            SciPad(onKey, model.degrees, Modifier.weight(1.1f).fillMaxHeight(), flexible = true)
                        }
                        Keypad(onKey, Modifier.weight(1.2f).fillMaxHeight(), flexible = true)
                    }
                    showScientific -> {
                        // Téléphone en portrait avec les fonctions scientifiques : toutes les zones se partagent la hauteur.
                        Display(model, onCopy, Modifier.weight(0.8f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp))
                        SciPad(onKey, model.degrees, Modifier.weight(1.4f).padding(horizontal = 16.dp, vertical = 4.dp), flexible = true)
                        Keypad(onKey, Modifier.weight(2.6f).padding(start = 16.dp, end = 16.dp, bottom = 16.dp), flexible = true)
                    }
                    else -> {
                        Display(model, onCopy, Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp))
                        Keypad(onKey, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), flexible = false)
                    }
                }
            }
        }
    }

    if (showHistory) {
        HistorySheet(
            history = history,
            onPick = {
                onPickHistory(it)
                showHistory = false
            },
            onClear = onClearHistory,
            onDismiss = { showHistory = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistorySheet(
    history: List<HistoryEntry>,
    onPick: (HistoryEntry) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    M3ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Historique", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (history.isNotEmpty()) M3Button(text = "Effacer", onClick = onClear)
        }
        if (history.isEmpty()) {
            Text(
                "Aucun calcul pour le moment.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(history) { entry -> HistoryRow(entry) { onPick(entry) } }
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Réutiliser ce résultat", onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = formatForDisplay(entry.expression) + " =",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = formatForDisplay(entry.result), style = MaterialTheme.typography.titleLarge)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Display(model: CalcModel, onCopy: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.End) {
        val preview = model.preview()
        if (preview != null) {
            Text(
                text = "= " + formatForDisplay(preview),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        val shown = if (model.error) "Erreur" else formatForDisplay(model.expression.ifEmpty { "0" })
        val size = when {
            shown.length <= 8 -> 57
            shown.length <= 11 -> 45
            shown.length <= 15 -> 36
            else -> 28
        }
        val copyText = model.clipboardText()
        Text(
            text = shown,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = size.sp, lineHeight = (size * 1.15f).sp),
            color = if (model.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 2,
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = { },
                    onLongClickLabel = "Copier le résultat",
                    onLongClick = { if (copyText != null) onCopy(copyText) }
                )
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

private enum class KeyRole { Digit, Function, Operator, Equals }

private data class KeySpec(val label: String, val description: String, val key: Key, val role: KeyRole)

private fun digit(d: Char) = KeySpec(d.toString(), d.toString(), Key.Digit(d), KeyRole.Digit)

private val keyRows = listOf(
    listOf(
        KeySpec("AC", "Tout effacer", Key.Clear, KeyRole.Function),
        KeySpec("±", "Changer de signe", Key.Negate, KeyRole.Function),
        KeySpec("%", "Pourcentage", Key.Percent, KeyRole.Function),
        KeySpec("÷", "Diviser", Key.Divide, KeyRole.Operator)
    ),
    listOf(digit('7'), digit('8'), digit('9'), KeySpec("×", "Multiplier", Key.Multiply, KeyRole.Operator)),
    listOf(digit('4'), digit('5'), digit('6'), KeySpec("−", "Moins", Key.Subtract, KeyRole.Operator)),
    listOf(digit('1'), digit('2'), digit('3'), KeySpec("+", "Plus", Key.Add, KeyRole.Operator)),
    listOf(
        digit('0'),
        KeySpec(",", "Virgule", Key.Dot, KeyRole.Digit),
        KeySpec("⌫", "Effacer le dernier caractère", Key.Backspace, KeyRole.Function),
        KeySpec("=", "Égal", Key.Equals, KeyRole.Equals)
    )
)

private fun sciRows(degrees: Boolean): List<List<KeySpec?>> = listOf(
    listOf(
        KeySpec("sin", "Sinus", Key.Function("sin"), KeyRole.Function),
        KeySpec("cos", "Cosinus", Key.Function("cos"), KeyRole.Function),
        KeySpec("tan", "Tangente", Key.Function("tan"), KeyRole.Function),
        KeySpec(if (degrees) "DEG" else "RAD", "Basculer entre degrés et radians", Key.ToggleAngle, KeyRole.Operator)
    ),
    listOf(
        KeySpec("ln", "Logarithme népérien", Key.Function("ln"), KeyRole.Function),
        KeySpec("log", "Logarithme décimal", Key.Function("log"), KeyRole.Function),
        KeySpec("√", "Racine carrée", Key.Function("√"), KeyRole.Function),
        KeySpec("x²", "Carré", Key.Square, KeyRole.Function)
    ),
    listOf(
        KeySpec("(", "Parenthèse ouvrante", Key.OpenParen, KeyRole.Function),
        KeySpec(")", "Parenthèse fermante", Key.CloseParen, KeyRole.Function),
        KeySpec("xʸ", "Puissance", Key.Power, KeyRole.Function),
        KeySpec("n!", "Factorielle", Key.Factorial, KeyRole.Function)
    ),
    listOf(
        KeySpec("π", "Pi", Key.Constant('π'), KeyRole.Function),
        KeySpec("e", "Nombre e", Key.Constant('e'), KeyRole.Function),
        KeySpec("1/x", "Inverse", Key.Reciprocal, KeyRole.Function),
        null
    )
)

@Composable
private fun Keypad(onKey: (Key) -> Unit, modifier: Modifier = Modifier, flexible: Boolean) {
    KeyGrid(
        rows = keyRows,
        onKey = onKey,
        modifier = modifier,
        flexible = flexible,
        fixedHeight = 72,
        textStyle = MaterialTheme.typography.headlineMedium,
        spacing = 12
    )
}

@Composable
private fun SciPad(onKey: (Key) -> Unit, degrees: Boolean, modifier: Modifier = Modifier, flexible: Boolean) {
    KeyGrid(
        rows = sciRows(degrees),
        onKey = onKey,
        modifier = modifier,
        flexible = flexible,
        fixedHeight = 48,
        textStyle = MaterialTheme.typography.titleMedium,
        spacing = 8
    )
}

@Composable
private fun KeyGrid(
    rows: List<List<KeySpec?>>,
    onKey: (Key) -> Unit,
    modifier: Modifier,
    flexible: Boolean,
    fixedHeight: Int,
    textStyle: TextStyle,
    spacing: Int
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.dp)) {
        rows.forEach { row ->
            Row(
                (if (flexible) Modifier.weight(1f) else Modifier).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.dp)
            ) {
                row.forEach { spec ->
                    val cell = Modifier.weight(1f).let { if (flexible) it.fillMaxHeight() else it.height(fixedHeight.dp) }
                    if (spec == null) {
                        Spacer(cell)
                    } else {
                        CalcKey(
                            spec = spec,
                            textStyle = textStyle,
                            modifier = cell,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onKey(spec.key)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(spec: KeySpec, textStyle: TextStyle, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val container = when (spec.role) {
        KeyRole.Digit -> colors.surfaceContainerHigh
        KeyRole.Function -> colors.secondaryContainer
        KeyRole.Operator -> colors.tertiaryContainer
        KeyRole.Equals -> colors.primary
    }
    val content = when (spec.role) {
        KeyRole.Digit -> colors.onSurface
        KeyRole.Function -> colors.onSecondaryContainer
        KeyRole.Operator -> colors.onTertiaryContainer
        KeyRole.Equals -> colors.onPrimary
    }
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = spec.description },
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = spec.label,
                style = textStyle,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}
