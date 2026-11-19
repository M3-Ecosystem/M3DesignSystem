package com.m3.designsystem.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.theme.M3Dimensions

@Composable
fun M3Button(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = M3Dimensions.buttonMinHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium
    ) { Text(text) }
}

@Composable
fun M3OutlinedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = M3Dimensions.buttonMinHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium
    ) { Text(text) }
}
