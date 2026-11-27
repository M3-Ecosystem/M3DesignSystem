package com.m3.designsystem.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle

/**
 * Boîte de dialogue. [icon] est optionnel : avec une icône, le titre est centré (boîte « S'abonner » de ReadYou).
 */
@Composable
fun M3Dialog(
    title: String,
    message: String,
    confirmText: String = "OK",
    dismissText: String? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    icon: (@Composable () -> Unit)? = null
) {
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    // ReadYou : AlertDialog sans surcharge (forme extraLarge du thème = 28 dp, conteneur par défaut).
    val shape = MaterialTheme.shapes.extraLarge
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = if (readYou) AlertDialogDefaults.containerColor else MaterialTheme.colorScheme.surface,
        icon = icon,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText) } },
        dismissButton = dismissText?.let {
            { TextButton(onClick = onDismiss) { Text(it) } }
        }
    )
}

/**
 * Dialogue à choix unique (RadioDialog de ReadYou) : titre titleLarge, lignes à coins extraLarge, bouton radio puis
 * libellé ; le choix ferme le dialogue. L'option choisie est en gras.
 */
@Composable
fun M3RadioDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    description: String? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            LazyColumn {
                if (description != null) {
                    item {
                        Text(description)
                        if (options.isNotEmpty()) Spacer(Modifier.height(16.dp))
                    }
                }
                itemsIndexed(options) { index, label ->
                    val selected = index == selectedIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.extraLarge)
                            .selectable(selected = selected) {
                                onSelected(index)
                                onDismiss()
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(horizontal = 12.dp))
                        Text(
                            text = label,
                            modifier = Modifier.padding(start = 6.dp),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else null
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}
