@file:OptIn(ExperimentalTextApi::class)

package com.m3.designsystem.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.m3.designsystem.R

// Définitions reprises de ReadYou (ui/theme/Type.kt). Police variable Google Sans Flex.
private fun gs(weight: Int, italic: Boolean = false) = Font(
    R.font.google_sans_flex,
    weight = FontWeight(weight),
    style = if (italic) FontStyle.Italic else FontStyle.Normal,
    variationSettings = if (italic) {
        FontVariation.Settings(FontVariation.weight(weight), FontVariation.italic(.5f))
    } else {
        FontVariation.Settings(FontVariation.weight(weight))
    }
)

val GoogleSansFontFamily = FontFamily(
    Font(R.font.google_sans_flex),
    gs(400), gs(500), gs(600), gs(700),
    gs(400, true), gs(500, true), gs(600, true), gs(700, true)
)
