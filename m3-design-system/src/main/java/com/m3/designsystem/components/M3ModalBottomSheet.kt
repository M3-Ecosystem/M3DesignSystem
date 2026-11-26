package com.m3.designsystem.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.ReadYouShape

/** Feuille modale générique. La gestion métier et l'état restent dans l'application hôte. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        ReadYouShape.topSheet
    } else {
        MaterialTheme.shapes.extraLarge
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        content()
    }
}
