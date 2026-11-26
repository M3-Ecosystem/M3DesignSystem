package com.m3.designsystem.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.M3Dimensions
import com.m3.designsystem.theme.ReadYouShape

@Composable
fun M3Button(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val shape = if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        ReadYouShape.pill
    } else {
        MaterialTheme.shapes.medium
    }
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = M3Dimensions.buttonMinHeight),
        enabled = enabled,
        shape = shape
    ) { Text(text) }
}

@Composable
fun M3OutlinedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val shape = if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        ReadYouShape.pill
    } else {
        MaterialTheme.shapes.medium
    }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = M3Dimensions.buttonMinHeight),
        enabled = enabled,
        shape = shape
    ) { Text(text) }
}
