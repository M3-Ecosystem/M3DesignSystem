package com.m3.designsystem.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle

/** Option typée d'un sélecteur segmenté. */
data class M3SegmentOption(val label: String, val value: String)

/** Sélecteur à choix unique pour les préférences et filtres d'interface. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3SegmentedButton(
    options: List<M3SegmentOption>,
    selectedValue: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (options.isEmpty()) return
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    val activeColor = if (readYou) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val activeContent = if (readYou) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = selectedValue == option.value,
                onClick = { onSelectionChange(option.value) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = activeColor,
                    activeContentColor = activeContent
                ),
                label = { Text(option.label) }
            )
        }
    }
}
