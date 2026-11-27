package com.m3.designsystem.components

import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.readyou.RYSelectionChip
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle

/** Chip de sélection. ReadYou : composant RYSelectionChip repris de ReadYou. */
@Composable
fun M3SelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        RYSelectionChip(
            content = label,
            selected = selected,
            modifier = modifier,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = { Text(label) },
            modifier = modifier,
            enabled = enabled,
            shape = MaterialTheme.shapes.large
        )
    }
}
