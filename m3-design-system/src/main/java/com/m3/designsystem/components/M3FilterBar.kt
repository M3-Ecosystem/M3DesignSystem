package com.m3.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.view.SoundEffectConstants
import androidx.compose.ui.graphics.vector.ImageVector
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.m3.designsystem.theme.palette.LocalReadYouThemeIndex
import com.m3.designsystem.theme.palette.ReadYouPalette
import com.m3.designsystem.theme.palette.onDark

/** Destination de la barre de filtres : icône contour (inactif) et icône pleine (actif). */
data class M3FilterItem(
    val label: String,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector = iconOutline
)

/** Affichage des libellés, comme les trois styles de la FilterBar de ReadYou. */
/** `Icon` est le défaut de ReadYou. `IconLabelHorizontal` n'apparaît que dans le Figma, pas dans l'application. */
enum class M3FilterBarStyle { Icon, IconLabel, IconLabelOnlySelected, IconLabelHorizontal }

/**
 * Barre de filtres/destinations du bas, équivalent de la FilterBar de ReadYou : rangée plate de NavigationBarItem,
 * 64 dp (icônes seules) ou 80 dp, espacement de 8 dp, indicateur choisi comme dans ReadYou (secondaryContainer avec
 * la palette système, sinon primaryContainer en clair et secondaryContainer en sombre), icône pleine sur l'actif, clic sonore.
 * Structure reprise de component/FilterBar.kt de ReadYou (GPL-3.0), généralisée à une liste d'items.
 */
@Composable
fun M3FilterBar(
    items: List<M3FilterItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: M3FilterBarStyle = M3FilterBarStyle.Icon,
    filledWhenSelected: Boolean = true,
    horizontalPadding: Dp = 0.dp,
    tonalElevation: Dp = 0.dp
) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    val themeIndex = LocalReadYouThemeIndex.current
    val indicator = if (themeIndex == ReadYouPalette.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        colors.secondaryContainer
    } else {
        colors.primaryContainer
    } onDark colors.secondaryContainer
    val containerHeight = if (style == M3FilterBarStyle.Icon) 64.dp else 80.dp
    if (style == M3FilterBarStyle.IconLabelHorizontal) {
        HorizontalFilterBar(items, selectedIndex, onItemSelected, modifier, indicator, filledWhenSelected, tonalElevation)
        return
    }

    Surface(
        color = colors.surfaceColorAtElevation(tonalElevation),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .defaultMinSize(minHeight = containerHeight)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.width(horizontalPadding))
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                NavigationBarItem(
                    modifier = Modifier.height(containerHeight),
                    selected = selected,
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onItemSelected(index)
                    },
                    alwaysShowLabel = style == M3FilterBarStyle.IconLabel,
                    icon = {
                        Icon(
                            imageVector = if (selected && filledWhenSelected) item.iconFilled else item.iconOutline,
                            contentDescription = item.label
                        )
                    },
                    label = if (style == M3FilterBarStyle.Icon) {
                        null
                    } else {
                        { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = indicator,
                        unselectedIconColor = colors.onSurfaceVariant,
                        selectedIconColor = colors.contentColorFor(indicator),
                        unselectedTextColor = colors.onSurfaceVariant,
                        selectedTextColor = colors.onSurface
                    )
                )
            }
            Spacer(Modifier.width(horizontalPadding))
        }
    }
}

/**
 * Style du Figma : l'élément actif est une pilule horizontale (icône + libellé en majuscules), les autres sont des
 * icônes seules ; fond de la page, fin trait au-dessus. Mesures relevées sur les captures (échelle 2,12 px/dp sur un
 * écran de 411 dp) : barre ~56 dp, pilule ~32 dp, espacement ~24 dp. Valeurs approchées, à comparer à l'écran.
 */
@Composable
private fun HorizontalFilterBar(
    items: List<M3FilterItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier,
    indicator: androidx.compose.ui.graphics.Color,
    filledWhenSelected: Boolean,
    tonalElevation: Dp
) {
    val view = LocalView.current
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surfaceColorAtElevation(tonalElevation), modifier = modifier) {
        androidx.compose.foundation.layout.Column {
            androidx.compose.material3.HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                    .height(56.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .then(if (selected) Modifier.background(indicator) else Modifier)
                            .selectable(selected = selected, role = Role.Tab) {
                                view.playSoundEffect(SoundEffectConstants.CLICK)
                                onItemSelected(index)
                            }
                            .padding(horizontal = if (selected) 12.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (selected && filledWhenSelected) item.iconFilled else item.iconOutline,
                            contentDescription = item.label,
                            tint = if (selected) colors.contentColorFor(indicator) else colors.onSurfaceVariant
                        )
                        if (selected) {
                            Text(
                                text = item.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
