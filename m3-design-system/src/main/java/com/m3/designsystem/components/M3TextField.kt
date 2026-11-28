package com.m3.designsystem.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3Dimensions
import com.m3.designsystem.theme.M3ThemeStyle

/**
 * Champ texte. ReadYou : champ à trait du bas, conteneur transparent, texte indicatif atténué (couleurs de
 * RYTextField, observé aussi dans la boîte « S'abonner » de l'application). M3 d'origine : champ à contour.
 */
@Composable
fun M3TextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.defaultMinSize(minHeight = M3Dimensions.inputMinHeight),
            placeholder = { Text(label) },
            enabled = enabled,
            singleLine = singleLine,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f),
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f)
            )
        )
    } else {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.defaultMinSize(minHeight = M3Dimensions.inputMinHeight),
            label = { Text(label) },
            enabled = enabled,
            singleLine = singleLine,
            shape = MaterialTheme.shapes.medium
        )
    }
}
