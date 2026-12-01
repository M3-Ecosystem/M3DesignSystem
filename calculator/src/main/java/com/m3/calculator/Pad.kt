package com.m3.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.m3.designsystem.theme.palette.LocalReadYouThemeIndex
import com.m3.designsystem.theme.palette.M3BrandColors
import com.m3.designsystem.theme.palette.ReadYouPalette

/** Couleur d'une touche : chiffre, fonction, opérateur ou touche principale. */
internal enum class KeyRole { Digit, Function, Operator, Equals }

/** Une touche de clavier : libellé (ou icône), description pour l'accessibilité, rôle de couleur et action. */
internal data class PadKey(
    val label: String,
    val description: String,
    val role: KeyRole,
    val icon: ImageVector? = null,
    val onPress: () -> Unit
)

/** Grille de touches partagée par la calculatrice et le convertisseur. `null` laisse une case vide. */
@Composable
internal fun KeyGrid(
    rows: List<List<PadKey?>>,
    modifier: Modifier,
    flexible: Boolean,
    fixedHeight: Int,
    textStyle: TextStyle,
    spacing: Int
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.dp)) {
        rows.forEach { row ->
            Row(
                (if (flexible) Modifier.weight(1f) else Modifier).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.dp)
            ) {
                row.forEach { key ->
                    val cell = Modifier.weight(1f).let { if (flexible) it.fillMaxHeight() else it.height(fixedHeight.dp) }
                    if (key == null) {
                        Spacer(cell)
                    } else {
                        CalcKey(
                            key = key,
                            textStyle = textStyle,
                            modifier = cell,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                key.onPress()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(key: PadKey, textStyle: TextStyle, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    // Palette M3 : la touche « = » prend le vert d'accent de la marque (texte marine) ; les autres palettes gardent la couleur primaire.
    val brandEquals = LocalReadYouThemeIndex.current == ReadYouPalette.M3
    val container = when (key.role) {
        KeyRole.Digit -> colors.surfaceContainerHigh
        KeyRole.Function -> colors.secondaryContainer
        KeyRole.Operator -> colors.tertiaryContainer
        KeyRole.Equals -> if (brandEquals) M3BrandColors.green else colors.primary
    }
    val preferredContent = when (key.role) {
        KeyRole.Digit -> colors.onSurface
        KeyRole.Function -> colors.onSecondaryContainer
        KeyRole.Operator -> colors.onTertiaryContainer
        KeyRole.Equals -> if (brandEquals) M3BrandColors.navy else colors.onPrimary
    }
    // Preserve the palette's intended foreground whenever it meets WCAG AA.
    // Fall back to the higher-contrast black/white foreground when a palette
    // produces an unreadable key (notably the first M3 brand palette).
    val backgroundLuminance = container.luminance()
    val foregroundLuminance = preferredContent.luminance()
    val contrast = (maxOf(backgroundLuminance, foregroundLuminance) + 0.05f) /
        (minOf(backgroundLuminance, foregroundLuminance) + 0.05f)
    val blackContrast = (backgroundLuminance + 0.05f) / 0.05f
    val whiteContrast = 1.05f / (backgroundLuminance + 0.05f)
    val content = if (contrast >= 4.5f) preferredContent
        else if (blackContrast >= whiteContrast) Color.Black else Color.White
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = key.description },
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (key.icon != null) {
                Icon(
                    key.icon,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            } else {
                Text(
                    text = key.label,
                    style = textStyle,
                    color = content,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    }
}
