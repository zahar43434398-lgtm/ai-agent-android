package com.example.aiagent.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.aiagent.data.Prefs
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(prefs: Prefs, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var apiKey by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var maxSteps by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val s = prefs.snapshot()
        apiKey = s.apiKey
        baseUrl = s.baseUrl
        model = s.model
        maxSteps = s.maxSteps.toString()
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Настройки", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onBack) { Text("Назад") }
        }
        OutlinedTextField(apiKey, { apiKey = it }, label = { Text("API-ключ") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(baseUrl, { baseUrl = it }, label = { Text("Base URL") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(model, { model = it }, label = { Text("Модель") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(maxSteps, { maxSteps = it }, label = { Text("Лимит шагов") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            scope.launch {
                prefs.setApiKey(apiKey)
                prefs.setBaseUrl(baseUrl)
                prefs.setModel(model)
                prefs.setMaxSteps(maxSteps.toIntOrNull() ?: 15)
                onBack()
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить") }
        Text(
            "Включи службу: Настройки Android → Специальные возможности → AI Agent → Вкл.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
