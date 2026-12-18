package com.example.aiagent.llm

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.2
)

@Serializable
data class Choice(val message: ChatMessage)
@Serializable
data class ChatResponse(val choices: List<Choice>)

class LlmClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun chat(settings: com.example.aiagent.data.Settings, messages: List<ChatMessage>): String {
        val body = json.encodeToString(ChatRequest.serializer(),
            ChatRequest(settings.model, messages))
            .toRequestBody("application/json".toMediaType())

        val req = Request.Builder()
            .url("${settings.baseUrl.trimEnd('/')}/chat/completions")
            .addHeader("Authorization", "Bearer ${settings.apiKey}")
            .post(body)
            .build()

        http.newCall(req).execute().use { resp ->
            val text = resp.body?.string() ?: error("Пустой ответ")
            if (!resp.isSuccessful) error("HTTP ${resp.code}: $text")
            val parsed = json.decodeFromString(ChatResponse.serializer(), text)
            return parsed.choices.firstOrNull()?.message?.content
                ?: error("Нет choices в ответе")
        }
    }
}
