package com.m3.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
import com.m3.designsystem.readyou.Banner
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    val shape = if (readYou) {
        ReadYouShape.largeCard
    } else {
        MaterialTheme.shapes.large
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = if (readYou) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (readYou) MaterialTheme.colorScheme.onPrimaryFixed else MaterialTheme.colorScheme.onSecondaryContainer,
        shape = shape
    ) {
        Column(
            modifier = if (readYou) {
                Modifier.heightIn(min = 88.dp).padding(horizontal = Space.s4, vertical = Space.s5)
            } else {
                Modifier.padding(horizontal = Space.s4, vertical = Space.s3)
            },
            content = content
        )
    }
}

/**
 * Banner structuré (titre, description, icône, action, clic). ReadYou : composant Banner repris de ReadYou.
 * M3 d'origine : conteneur secondaryContainer avec le texte.
 */
@Composable
fun M3Banner(
    title: String,
    modifier: Modifier = Modifier,
    desc: String? = null,
    icon: ImageVector? = null,
    action: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        Banner(modifier = modifier, title = title, desc = desc, icon = icon, action = action, onClick = onClick)
    } else {
        M3Banner(modifier = modifier) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (desc != null) Text(desc, style = MaterialTheme.typography.bodyMedium)
            action?.invoke()
        }
    }
}
