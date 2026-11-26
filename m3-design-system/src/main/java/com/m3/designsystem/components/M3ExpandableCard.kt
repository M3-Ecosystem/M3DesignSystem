package com.m3.designsystem.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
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
import com.m3.designsystem.theme.ReadYouMotion
import com.m3.designsystem.theme.ReadYouShape
import com.m3.designsystem.theme.Space

/** Carte extensible avec transitions et sémantique d'accessibilité adaptées au thème actif. */
@Composable
fun M3ExpandableCard(
    title: String,
    expanded: Boolean,
    onExpandedChange: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val readYou = LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou
    val duration = if (readYou) ReadYouMotion.emphasized else M3Motion.emphasized
    val shape = if (readYou) ReadYouShape.card else MaterialTheme.shapes.large
    val rotation = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = duration),
        label = "expandIconRotation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = duration)),
        shape = shape
    ) {
        Column(Modifier.padding(Space.s4)) {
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
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation.value)
                )
            }
            M3AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(top = Space.s3)) {
                    content()
                }
            }
        }
    }
}
