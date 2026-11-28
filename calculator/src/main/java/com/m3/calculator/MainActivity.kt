package com.m3.calculator

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3.designsystem.components.M3AnimatedVisibility
import com.m3.designsystem.components.M3Card
import com.m3.designsystem.components.M3PalettePicker
import com.m3.designsystem.components.M3SegmentOption
import com.m3.designsystem.components.M3SegmentedButton
import com.m3.designsystem.components.M3TopBar
import com.m3.designsystem.theme.M3AdaptiveTheme
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var identity by rememberSaveable { mutableStateOf("readyou") }
            var darkChoice by rememberSaveable { mutableStateOf("system") }
            var themeIndex by rememberSaveable { mutableStateOf(5) }
            var model by rememberSaveable(stateSaver = ModelSaver) { mutableStateOf(CalcModel()) }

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
                    onKey = { model = model.press(it) },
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
    save = { listOf(it.expression, it.evaluated, it.error) },
    restore = { CalcModel(it[0] as String, it[1] as Boolean, it[2] as Boolean) }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorScreen(
    model: CalcModel,
    onKey: (Key) -> Unit,
    identity: String,
    onIdentityChange: (String) -> Unit,
    darkChoice: String,
    onDarkChoiceChange: (String) -> Unit,
    themeIndex: Int,
    onThemeIndexChange: (Int) -> Unit
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            M3TopBar(
                title = "Calculatrice",
                actions = {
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
            Display(model, Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp))
            Keypad(onKey, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp))
        }
    }
}

@Composable
private fun Display(model: CalcModel, modifier: Modifier = Modifier) {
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
        Text(
            text = shown,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = size.sp, lineHeight = (size * 1.15f).sp),
            color = if (model.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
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

@Composable
private fun Keypad(onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        keyRows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { spec ->
                    CalcKey(
                        spec = spec,
                        modifier = Modifier.weight(1f),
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

@Composable
private fun CalcKey(spec: KeySpec, onClick: () -> Unit, modifier: Modifier = Modifier) {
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
        modifier = modifier.height(72.dp).semantics { contentDescription = spec.description },
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = spec.label,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}
