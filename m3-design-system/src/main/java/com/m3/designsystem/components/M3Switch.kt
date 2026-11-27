package com.m3.designsystem.components

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.m3.designsystem.readyou.RYSwitch
import com.m3.designsystem.theme.LocalM3ThemeStyle
import com.m3.designsystem.theme.M3ThemeStyle

/** Interrupteur. ReadYou : RYSwitch (coche dans le curseur). */
@Composable
fun M3Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (LocalM3ThemeStyle.current == M3ThemeStyle.ReadYou) {
        RYSwitch(
            modifier = modifier,
            activated = checked,
            enable = enabled,
            onClick = { onCheckedChange(!checked) }
        )
    } else {
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled)
    }
}
