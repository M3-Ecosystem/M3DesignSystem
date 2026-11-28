package com.m3.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.m3.designsystem.motion.Direction
import com.m3.designsystem.motion.sharedXAxisTransitionSlow

/**
 * Disposition liste/détail adaptative, sans dépendance supplémentaire.
 * Large (>= [twoPaneMinWidth]) : liste et détail côte à côte. Étroit : un seul volet, avec la transition d'axe partagé de ReadYou (sharedXAxisTransitionSlow).
 * Le seuil par défaut est le point de rupture "Expanded" de Material (840 dp) ; ce n'est pas une valeur relevée
 * dans ReadYou (qui s'appuie sur Material3 Adaptive), à ajuster après comparaison à l'écran.
 */
@Composable
fun M3ListDetail(
    showDetail: Boolean,
    list: @Composable () -> Unit,
    detail: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    detailPlaceholder: @Composable () -> Unit = {},
    twoPaneMinWidth: Dp = 840.dp,
    listPaneWidth: Dp = 360.dp
) {
    val forward = sharedXAxisTransitionSlow(Direction.Forward)
    val backward = sharedXAxisTransitionSlow(Direction.Backward)
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (maxWidth >= twoPaneMinWidth) {
            Row(Modifier.fillMaxSize()) {
                Row(Modifier.width(listPaneWidth).fillMaxHeight()) { list() }
                Row(Modifier.weight(1f).fillMaxHeight()) {
                    if (showDetail) detail() else detailPlaceholder()
                }
            }
        } else {
            AnimatedContent(
                targetState = showDetail,
                transitionSpec = { if (targetState) forward else backward },
                label = "m3ListDetail"
            ) { detailVisible ->
                if (detailVisible) detail() else list()
            }
        }
    }
}
