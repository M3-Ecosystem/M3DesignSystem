package com.m3.designsystem.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Élément d'article, mise en page de ArticleItem de ReadYou (marges 12 + 12 dp, coins 20 dp, nom du flux en
 * tertiary, titre titleMedium interligne 22 sp, description bodySmall, miniature de 80 dp à coins 20 dp,
 * opacité 50 % quand l'article est lu). Le chargement d'image est laissé à l'appelant via [thumbnail].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun M3ArticleItem(
    feedName: String,
    title: String,
    time: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    isStarred: Boolean = false,
    isUnread: Boolean = true,
    feedIcon: (@Composable () -> Unit)? = null,
    thumbnail: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    starredDescription: String = "Favori"
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .padding(horizontal = 12.dp)
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(12.dp)
            .alpha(if (isUnread || isStarred) 1f else 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = feedName,
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = if (feedIcon != null) 30.dp else 0.dp, end = 10.dp)
            )
            if (isStarred) {
                val iconSize = with(LocalDensity.current) { LocalTextStyle.current.fontSize.toDp() }
                Icon(
                    Icons.Rounded.Star, contentDescription = starredDescription,
                    modifier = Modifier.size(iconSize).padding(end = 2.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Text(time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            if (feedIcon != null) {
                feedIcon()
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 22.sp),
                    maxLines = if (description.isNullOrBlank()) 4 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            if (thumbnail != null) {
                Row(Modifier.padding(start = 10.dp).size(80.dp).clip(shape)) { thumbnail() }
            }
        }
    }
}
