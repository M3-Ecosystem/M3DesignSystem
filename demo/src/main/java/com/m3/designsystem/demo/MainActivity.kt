package com.m3.designsystem.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.m3.designsystem.components.M3Button
import com.m3.designsystem.components.M3Card
import com.m3.designsystem.components.M3TextField
import com.m3.designsystem.components.M3TopBar
import com.m3.designsystem.theme.M3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var forceDark by remember { mutableStateOf<Boolean?>(null) }
            val dark = forceDark ?: isSystemInDarkTheme()
            M3Theme(darkTheme = dark) {
                var note by remember { mutableStateOf("") }
                var count by remember { mutableIntStateOf(0) }
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    M3TopBar(title = "M3 Design System")
                    M3Card(modifier = Modifier.fillMaxWidth()) {
                        Text("Fondations visuelles", style = MaterialTheme.typography.titleLarge)
                        Text("Palette de base, formes, espacements et opacités.")
                    }
                    M3TextField(
                        value = note, onValueChange = { note = it },
                        label = "Écrire une note", modifier = Modifier.fillMaxWidth()
                    )
                    M3Button(
                        text = "Action de démonstration ($count)",
                        onClick = { count++ }, modifier = Modifier.fillMaxWidth()
                    )
                    Text("Thème sombre")
                    Switch(checked = dark, onCheckedChange = { forceDark = it })
                }
            }
        }
    }
}
