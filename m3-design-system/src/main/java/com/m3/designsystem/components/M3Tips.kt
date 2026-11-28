package com.m3.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.readyou.Tips

/** Bloc d'aide discret : composant Tips repris de ReadYou. */
@Composable
fun M3Tips(
    text: String,
    modifier: Modifier = Modifier,
    iconDescription: String? = null
) {
    Tips(modifier = modifier, text = text, iconDescription = iconDescription)
}
