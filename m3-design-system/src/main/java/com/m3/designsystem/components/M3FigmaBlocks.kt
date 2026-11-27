package com.m3.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.RowScope

/**
 * Blocs de filtre de date du Figma (7d, 3d, 1d + action) : 56 dp, coins 12 dp comme BlockButton ; l'action est en primaryFixed.
 * Mesures relevées sur les captures (échelle 2,12 px/dp), à comparer à l'écran.
 */
@Composable
fun M3DateFilterRow(
    options: List<String>,
    actionLabel: String,
    onOptionClick: (Int) -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, label ->
            FilterBlock(label, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurfaceVariant,
                Modifier.weight(1f)) { onOptionClick(index) }
        }
        FilterBlock(actionLabel, MaterialTheme.colorScheme.primaryFixed, MaterialTheme.colorScheme.onPrimaryFixed,
            Modifier.weight(2.6f), onActionClick)
    }
}

@Composable
private fun FilterBlock(text: String, container: androidx.compose.ui.graphics.Color, content: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(12.dp),
        color = container,
        contentColor = content
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

/**
 * Élément de flux (liste des flux) : pilule, pastille d'avatar, nom, compteur dans une petite pilule.
 */
@Composable
fun M3FeedItem(
    name: String,
    count: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inGroup: Boolean = false,
    avatar: @Composable () -> Unit = {
        Box(Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.outline))
    }
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = if (inGroup) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            avatar()
            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
            if (count != null) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Grande barre supérieure à titre agrandi (écrans Flow, Feeds, Settings du Figma) : titre displaySmall,
 * sous-titre optionnel, repliable au défilement via [scrollBehavior].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun M3LargeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    LargeTopAppBar(
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.displaySmall)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior
    )
}

/** Bouton flottant étendu (« Agree » du Figma) : icône + libellé, conteneur primaryContainer. */
@Composable
fun M3ExtendedFab(
    text: String,
    icon: ImageVector = Icons.Rounded.Check,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        icon = { Icon(icon, contentDescription = null) },
        text = { Text(text, style = MaterialTheme.typography.titleMedium) }
    )
}

/**
 * Carte sélectionnable (sélecteur de style de la page de lecture) : coins 28 dp, bordure primary de 4 dp si
 * sélectionnée. Mesures relevées sur les captures (échelle 2,12 px/dp), à comparer à l'écran.
 */
@Composable
fun M3SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .then(if (selected) Modifier.border(4.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.extraLarge) else Modifier)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}
