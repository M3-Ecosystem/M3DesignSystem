package com.m3.designsystem.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.m3.designsystem.components.M3Banner
import com.m3.designsystem.components.M3Button
import com.m3.designsystem.components.M3Card
import com.m3.designsystem.components.M3SelectionChip
import com.m3.designsystem.components.M3TextField
import com.m3.designsystem.components.M3TopBar
import com.m3.designsystem.theme.M3OriginalTheme
import com.m3.designsystem.theme.ReadYouTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var useReadYou by remember { mutableStateOf(true) }
            var forceDark by remember { mutableStateOf<Boolean?>(null) }
            val dark = forceDark ?: isSystemInDarkTheme()

            val content: @Composable () -> Unit = {
                DemoScreen(
                    useReadYou = useReadYou,
                    onThemeChange = { useReadYou = it },
                    dark = dark,
                    onDarkChange = { forceDark = it }
                )
            }

            if (useReadYou) ReadYouTheme(darkTheme = dark, content = content)
            else M3OriginalTheme(darkTheme = dark, content = content)
        }
    }
}

@Composable
private fun DemoScreen(
    useReadYou: Boolean,
    onThemeChange: (Boolean) -> Unit,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit
) {
    var note by remember { mutableStateOf("") }
    var count by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        M3TopBar(title = if (useReadYou) "ReadYou Theme" else "M3 Original Theme")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            M3SelectionChip("ReadYou", useReadYou, { onThemeChange(true) })
            M3SelectionChip("M3 Original", !useReadYou, { onThemeChange(false) })
        }

        M3Card(modifier = Modifier.fillMaxWidth()) {
            Text("Deux identités, zéro mélange", style = MaterialTheme.typography.titleLarge)
            Text("Les composants partagés héritent uniquement du thème sélectionné.")
        }

        M3Banner {
            Text("Aperçu des couleurs et des surfaces", style = MaterialTheme.typography.titleMedium)
            Text("Les accents, les formes et les contrastes suivent le thème actif.")
        }

        M3TextField(
            value = note,
            onValueChange = { note = it },
            label = "Écrire une note",
            modifier = Modifier.fillMaxWidth()
        )

        M3Button(
            text = "Action de démonstration ($count)",
            onClick = { count++ },
            modifier = Modifier.fillMaxWidth()
        )

        M3SelectionChip(
            label = "Élément sélectionné",
            selected = selected,
            onClick = { selected = !selected }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Thème sombre")
            Switch(checked = dark, onCheckedChange = onDarkChange)
        }
    }
}
