package com.m3.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.M3Dimensions
import com.m3.designsystem.theme.ReadYouShape

@Composable
fun M3Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        ReadYouShape.card
    } else {
        MaterialTheme.shapes.large
    }
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) 1.dp else 0.dp
        )
    ) {
        Column(Modifier.padding(M3Dimensions.cardContentPadding), content = content)
    }
}
