package com.example.aiagent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.example.aiagent.data.Prefs
import com.example.aiagent.ui.ChatScreen
import com.example.aiagent.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(applicationContext)
        setContent {
            MaterialTheme {
                var showSettings by remember { mutableStateOf(false) }
                if (showSettings) SettingsScreen(prefs) { showSettings = false }
                else ChatScreen(prefs) { showSettings = true }
            }
        }
    }
}
