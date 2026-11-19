package com.m3.designsystem.components

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun M3TopBar(title: String, modifier: Modifier = Modifier) {
    CenterAlignedTopAppBar(title = { Text(title) }, modifier = modifier)
}
