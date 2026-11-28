package com.m3.designsystem.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3Motion
import com.m3.designsystem.theme.M3ThemeStyle
import com.m3.designsystem.theme.ReadYouShape
import com.m3.designsystem.theme.Space

/** Carte extensible avec transitions et sémantique d'accessibilité adaptées au thème actif. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpandableCard(
    title: String,
    expanded: Boolean,
    onExpandedChange: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    val duration = M3Motion.emphasized
    val shape = if (readYou) ReadYouShape.largeCard else MaterialTheme.shapes.large
    val rotation = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (readYou) {
            MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
        } else {
            tween(durationMillis = duration)
        },
        label = "expandIconRotation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                // ReadYou : M3AnimatedVisibility anime déjà la hauteur ; éviter une double animation.
                if (readYou) Modifier else Modifier.animateContentSize(animationSpec = tween(durationMillis = duration))
            ),
        shape = shape,
        colors = if (readYou) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(Modifier.padding(if (readYou) PaddingValues(horizontal = 28.dp, vertical = 20.dp) else PaddingValues(Space.s4))) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        stateDescription = if (expanded) "Développé" else "Réduit"
                    }
                    .clickable(role = Role.Button, onClick = onExpandedChange),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (readYou) {
                    // Figma : chevron dans un cercle de 36 dp
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.rotate(rotation.value)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.rotate(rotation.value)
                    )
                }
            }
            M3AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(top = Space.s3)) {
                    content()
                }
            }
        }
    }
}
