package com.m3.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.ReadYouShape
import com.m3.designsystem.theme.Space

/** Variantes de surface indépendantes du contenu métier. */
enum class M3SurfaceStyle { Standard, Tonal, Elevated }

/** Surface partagée avec forme, couleur et élévation adaptées au thème actif. */
@Composable
fun M3Surface(
    modifier: Modifier = Modifier,
    style: M3SurfaceStyle = M3SurfaceStyle.Standard,
    contentPadding: Dp = Space.s4,
    content: @Composable ColumnScope.() -> Unit
) {
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    val color = when (style) {
        M3SurfaceStyle.Standard -> MaterialTheme.colorScheme.surface
        M3SurfaceStyle.Tonal -> MaterialTheme.colorScheme.surfaceContainerLow
        M3SurfaceStyle.Elevated -> MaterialTheme.colorScheme.surfaceContainer
    }
    val elevation = when (style) {
        M3SurfaceStyle.Standard -> 0.dp
        M3SurfaceStyle.Tonal -> 1.dp
        M3SurfaceStyle.Elevated -> if (readYou) 2.dp else 3.dp
    }
    Surface(
        modifier = modifier,
        shape = if (readYou) ReadYouShape.card else MaterialTheme.shapes.large,
        color = color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = elevation
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}
