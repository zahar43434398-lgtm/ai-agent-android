package com.example.aiagent.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.aiagent.agent.AgentLoop
import com.example.aiagent.data.Prefs
import com.example.aiagent.llm.LlmClient
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    prefs: Prefs,
    onOpenSettings: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<String>() }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val llm = remember { LlmClient() }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("AI Agent", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onOpenSettings, enabled = !busy) { Text("Настройки") }
        }
        HorizontalDivider()
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages) { msg ->
                Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(4.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Задание агенту…") },
                enabled = !busy,
                singleLine = true
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val task = input.trim()
                    if (task.isEmpty() || busy) return@Button
                    input = ""
                    busy = true
                    messages += "🧑 $task"
                    val loop = AgentLoop(context, prefs, llm) { log -> messages += log }
                    scope.launch {
                        loop.run(task)
                        busy = false
                    }
                },
                enabled = !busy
            ) { Text(if (busy) "…" else "▶") }
        }
        if (busy) {
            Text("Агент работает…", style = MaterialTheme.typography.labelSmall)
        }
    }
}
