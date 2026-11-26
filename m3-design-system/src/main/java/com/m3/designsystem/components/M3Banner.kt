package com.m3.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.ReadYouShape
import com.m3.designsystem.theme.Space

/**
 * Conteneur d'information adaptatif au thème.
 * Le contenu reste libre afin d'éviter de figer les usages métier des applications.
 */
@Composable
fun M3Banner(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        ReadYouShape.card
    } else {
        MaterialTheme.shapes.large
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = shape
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Space.s4, vertical = Space.s3),
            content = content
        )
    }
}
