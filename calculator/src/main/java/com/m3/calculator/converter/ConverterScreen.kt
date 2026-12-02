package com.m3.calculator.converter

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3.calculator.CalculatorEngine
import com.m3.calculator.KeyGrid
import com.m3.calculator.KeyRole
import com.m3.calculator.MINUS
import com.m3.calculator.PadKey
import com.m3.designsystem.components.M3Button
import com.m3.designsystem.components.M3ModalBottomSheet
import com.m3.designsystem.components.M3SearchField
import com.m3.designsystem.components.M3SelectionChip
import com.m3.designsystem.components.M3TopBar
import java.math.BigDecimal
import java.text.Normalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class CurrencyStatus { Idle, Loading, Error }

private val NumberInputSaver = Saver<NumberInput, String>(save = { it.text }, restore = { NumberInput(it) })
private const val RATES_MAX_AGE_MILLIS = 12L * 60 * 60 * 1000

private fun String.plain(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()

/** Écran du convertisseur : 13 catégories, deux unités au choix, clavier numérique, unités épinglées, devises en ligne. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(store: ConverterStore, onBack: () -> Unit, onCopy: (String) -> Unit) {
    var categoryName by rememberSaveable { mutableStateOf(store.lastCategory().name) }
    val category = UnitCategory.valueOf(categoryName)
    var fromId by rememberSaveable(categoryName) { mutableStateOf(store.fromUnit(category)) }
    var toId by rememberSaveable(categoryName) { mutableStateOf(store.toUnit(category)) }
    var input by rememberSaveable(stateSaver = NumberInputSaver) { mutableStateOf(NumberInput()) }
    var picker by rememberSaveable { mutableStateOf(0) } // 0 fermé, 1 unité de départ, 2 unité d'arrivée
    var pins by remember(categoryName) { mutableStateOf(store.pins(category)) }

    var rates by remember { mutableStateOf(store.loadRates()) }
    var status by remember { mutableStateOf(CurrencyStatus.Idle) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var handledTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(categoryName, refreshTick) {
        if (category != UnitCategory.CURRENCY) return@LaunchedEffect
        val stale = rates == null || store.ratesAgeMillis() > RATES_MAX_AGE_MILLIS || refreshTick != handledTick
        if (!stale) return@LaunchedEffect
        status = CurrencyStatus.Loading
        val fresh = withContext(Dispatchers.IO) { CurrencyFetcher.fetch() }
        handledTick = refreshTick
        if (fresh != null) {
            rates = fresh
            store.saveRates(fresh)
            status = CurrencyStatus.Idle
        } else {
            status = CurrencyStatus.Error
        }
    }

    val units = if (category == UnitCategory.CURRENCY) rates?.let { CurrencyCatalog.units(it) }.orEmpty() else UnitCatalog.units(category)
    val from = units.firstOrNull { it.id == fromId } ?: units.firstOrNull()
    val to = units.firstOrNull { it.id == toId } ?: units.firstOrNull()
    val result = if (from != null && to != null) UnitConverter.convert(input.value(), from, to) else null
    val resultText = if (category == UnitCategory.CURRENCY) UnitConverter.formatMoney(result) else UnitConverter.format(result)
    // Milliers séparés uniquement pour les devises (le texte copié reste sans espaces).
    val grouped = category == UnitCategory.CURRENCY
    val resultShown = if (grouped) UnitConverter.group(resultText) else resultText

    fun saveUnits(newFrom: String, newTo: String) {
        fromId = newFrom
        toId = newTo
        store.saveUnits(category, newFrom, newTo)
    }

    val keyRows: List<List<PadKey?>> = listOf(
        listOf(
            digitKey('7') { input = input.digit('7') }, digitKey('8') { input = input.digit('8') }, digitKey('9') { input = input.digit('9') },
            PadKey("⌫", "Effacer le dernier chiffre", KeyRole.Function) { input = input.backspace() }
        ),
        listOf(
            digitKey('4') { input = input.digit('4') }, digitKey('5') { input = input.digit('5') }, digitKey('6') { input = input.digit('6') },
            PadKey("AC", "Tout effacer", KeyRole.Function) { input = input.clear() }
        ),
        listOf(
            digitKey('1') { input = input.digit('1') }, digitKey('2') { input = input.digit('2') }, digitKey('3') { input = input.digit('3') },
            PadKey("", "Inverser les unités", KeyRole.Operator, Icons.Rounded.SwapVert) {
                if (from != null && to != null) {
                    if (result != null) input = NumberInput(CalculatorEngine.format(result))
                    saveUnits(to.id, from.id)
                }
            }
        ),
        listOf(
            PadKey("±", "Changer de signe", KeyRole.Function) { input = input.negate() },
            digitKey('0') { input = input.digit('0') },
            PadKey(",", "Virgule", KeyRole.Digit) { input = input.dot() },
            PadKey("", "Copier le résultat", KeyRole.Equals, Icons.Rounded.ContentCopy) {
                if (result != null) onCopy(resultText.replace(MINUS, '-'))
            }
        )
    )

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val twoPane = maxWidth >= 600.dp || maxWidth > maxHeight
            Column(Modifier.fillMaxSize()) {
                M3TopBar(
                    title = "Convertisseur",
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour à la calculatrice")
                        }
                    },
                    actions = {
                        if (category == UnitCategory.CURRENCY) {
                            IconButton(onClick = { refreshTick++ }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Actualiser les taux")
                            }
                        }
                    }
                )
                LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    items(UnitCategory.values().toList()) { c ->
                        M3SelectionChip(
                            label = c.label,
                            selected = c == category,
                            onClick = {
                                categoryName = c.name
                                store.saveCategory(c)
                            }
                        )
                    }
                }
                val content: @Composable (Modifier) -> Unit = { modifier ->
                    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CurrencyNotice(category, status, rates, onRetry = { refreshTick++ })
                        if (from != null && to != null) {
                            ValueCard(
                                unit = from,
                                valueText = input.display(grouped),
                                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                                onPickUnit = { picker = 1 },
                                onLongClickValue = null,
                                modifier = Modifier.weight(1f)
                            )
                            ValueCard(
                                unit = to,
                                valueText = resultShown,
                                container = MaterialTheme.colorScheme.primaryContainer,
                                onPickUnit = { picker = 2 },
                                onLongClickValue = if (result != null) ({ onCopy(resultText.replace(MINUS, '-')) }) else null,
                                modifier = Modifier.weight(1f),
                                live = true
                            )
                            Text(
                                text = "1 ${from.symbol} = ${UnitConverter.formatShort(UnitConverter.convert(BigDecimal.ONE, from, to))} ${to.symbol}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            Box(Modifier.weight(1f))
                        }
                    }
                }
                if (twoPane) {
                    Row(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        content(Modifier.weight(1f).fillMaxHeight())
                        KeyGrid(keyRows, Modifier.weight(1f).fillMaxHeight(), flexible = true, fixedHeight = 64, textStyle = MaterialTheme.typography.headlineMedium, spacing = 12)
                    }
                } else {
                    content(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp))
                    KeyGrid(
                        keyRows,
                        Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                        flexible = false, fixedHeight = 64, textStyle = MaterialTheme.typography.headlineMedium, spacing = 12
                    )
                }
            }
        }
    }

    if (picker != 0 && units.isNotEmpty()) {
        UnitPickerSheet(
            units = units,
            selectedId = if (picker == 1) from?.id else to?.id,
            pins = pins,
            onPick = { unit ->
                if (picker == 1) saveUnits(unit.id, toId) else saveUnits(fromId, unit.id)
                picker = 0
            },
            onTogglePin = { unit ->
                pins = if (unit.id in pins) pins - unit.id else pins + unit.id
                store.savePins(category, pins)
            },
            onDismiss = { picker = 0 }
        )
    }
}

private fun digitKey(d: Char, onPress: () -> Unit) = PadKey(d.toString(), d.toString(), KeyRole.Digit, null, onPress)

@Composable
private fun CurrencyNotice(category: UnitCategory, status: CurrencyStatus, rates: CurrencyRates?, onRetry: () -> Unit) {
    if (category != UnitCategory.CURRENCY) return
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    when {
        status == CurrencyStatus.Loading ->
            Text("Mise à jour des taux…", style = MaterialTheme.typography.bodyMedium, color = color)
        rates == null -> {
            Text("Une connexion Internet est nécessaire pour obtenir les taux de change.", style = MaterialTheme.typography.bodyMedium, color = color)
            M3Button(text = "Réessayer", onClick = onRetry)
        }
        status == CurrencyStatus.Error ->
            Text("Hors ligne : taux du ${rates.date}.", style = MaterialTheme.typography.bodyMedium, color = color)
        else ->
            Text("Taux du ${rates.date} (fawazahmed0/currency-api).", style = MaterialTheme.typography.bodyMedium, color = color)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ValueCard(
    unit: UnitDef,
    valueText: String,
    container: Color,
    onPickUnit: () -> Unit,
    onLongClickValue: (() -> Unit)?,
    modifier: Modifier = Modifier,
    live: Boolean = false
) {
    Surface(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = container) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Choisir l'unité", onClick = onPickUnit)
                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${unit.name} (${unit.symbol})", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                val size = when {
                    valueText.length <= 9 -> 45
                    valueText.length <= 13 -> 36
                    valueText.length <= 18 -> 28
                    else -> 22
                }
                var valueModifier = Modifier.fillMaxWidth()
                if (onLongClickValue != null) {
                    valueModifier = valueModifier.combinedClickable(
                        onClick = { },
                        onLongClickLabel = "Copier le résultat",
                        onLongClick = onLongClickValue
                    )
                }
                if (live) valueModifier = valueModifier.semantics { liveRegion = LiveRegionMode.Polite }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = size.sp, lineHeight = (size * 1.15f).sp),
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    modifier = valueModifier
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitPickerSheet(
    units: List<UnitDef>,
    selectedId: String?,
    pins: Set<String>,
    onPick: (UnitDef) -> Unit,
    onTogglePin: (UnitDef) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val needle = query.plain()
    val filtered = units
        .filter { needle.isEmpty() || it.name.plain().contains(needle) || it.symbol.plain().contains(needle) }
        .sortedByDescending { it.id in pins }
    M3ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        M3SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Rechercher une unité",
            onClear = { query = "" }
        )
        if (filtered.isEmpty()) {
            Text(
                "Aucune unité trouvée.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(Modifier.heightIn(max = 460.dp).padding(top = 8.dp)) {
                items(filtered, key = { it.id }) { unit ->
                    val selected = unit.id == selectedId
                    val pinned = unit.id in pins
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .clickable(onClickLabel = "Choisir cette unité") { onPick(unit) }
                            .padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                            Text(unit.name, style = MaterialTheme.typography.bodyLarge)
                            Text(unit.symbol, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onTogglePin(unit) }) {
                            Icon(
                                if (pinned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = if (pinned) "Retirer des unités épinglées" else "Épingler cette unité"
                            )
                        }
                    }
                }
            }
        }
    }
}
