package com.m3.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.ReadYouShape

/**
 * Feuille modale générique. La gestion métier et l'état restent dans l'application hôte.
 * ReadYou (BottomDrawer) : coins hauts 28 dp, élévation tonale 6 dp, poignée 30x4 dp (outline à 20 %) à 8 dp du
 * haut, contenu avec marge horizontale de 28 dp et 28 dp en bas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            shape = ReadYouShape.sheet,
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            dragHandle = {
                Box(
                    Modifier
                        .padding(top = 8.dp)
                        .size(30.dp, 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                )
            }
        ) {
            Column(Modifier.padding(horizontal = 28.dp)) {
                content()
                Spacer(Modifier.height(28.dp))
            }
        }
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            content()
        }
    }
}
