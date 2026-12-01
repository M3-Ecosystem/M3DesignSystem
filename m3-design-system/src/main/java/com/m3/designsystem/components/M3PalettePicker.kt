package com.m3.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.palette.ReadYouPalette
import com.m3.designsystem.theme.palette.TonalPalettes

/**
 * Sélecteur de palette (écran « Couleur et style ») : cartes carrées de 80 dp à coins 24 dp, pastille ronde de
 * 48 dp en trois secteurs, coche sur la carte choisie. Mesures relevées sur l'application réelle (~2,84 px/dp) ;
 * la répartition des couleurs du disque est une approximation, à comparer à l'écran.
 */
@Composable
fun M3PalettePicker(
    palettes: List<TonalPalettes>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(palettes) { index, palette ->
            val selected = index == selectedIndex
            val label = ReadYouPalette.label(index)
            Column(
                modifier = Modifier
                    .width(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(role = Role.RadioButton) { onSelected(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    val top = palette primary 90
                    val bottomLeft = palette tertiary 90
                    val bottomRight = palette secondary 50
                    Canvas(Modifier.size(48.dp).clip(CircleShape)) {
                        drawArc(top, 180f, 180f, true, Offset.Zero, Size(size.width, size.height))
                        drawArc(bottomLeft, 90f, 90f, true, Offset.Zero, Size(size.width, size.height))
                        drawArc(bottomRight, 0f, 90f, true, Offset.Zero, Size(size.width, size.height))
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(palette primary 40),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = palette primary 100, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                // Nom de la palette (M3, Bleu, Rose, Violet, Jaune, Perso, Material You) : sans lui, impossible de savoir laquelle est laquelle.
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
