package com.example.aiagent.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("agent_prefs")

class Prefs(private val context: Context) {
    companion object {
        val KEY_API_KEY = stringPreferencesKey("api_key")
        val KEY_BASE_URL = stringPreferencesKey("base_url")
        val KEY_MODEL = stringPreferencesKey("model")
        val KEY_MAX_STEPS = intPreferencesKey("max_steps")
    }

    val apiKey = context.dataStore.data.map { it[KEY_API_KEY] ?: "" }
    val baseUrl = context.dataStore.data.map { it[KEY_BASE_URL] ?: "https://api.openai.com/v1" }
    val model = context.dataStore.data.map { it[KEY_MODEL] ?: "gpt-4o-mini" }
    val maxSteps = context.dataStore.data.map { it[KEY_MAX_STEPS] ?: 15 }

    suspend fun setApiKey(v: String) = context.dataStore.edit { it[KEY_API_KEY] = v }
    suspend fun setBaseUrl(v: String) = context.dataStore.edit { it[KEY_BASE_URL] = v }
    suspend fun setModel(v: String) = context.dataStore.edit { it[KEY_MODEL] = v }
    suspend fun setMaxSteps(v: Int) = context.dataStore.edit { it[KEY_MAX_STEPS] = v }

    suspend fun snapshot(): Settings = Settings(
        apiKey = apiKey.first(),
        baseUrl = baseUrl.first(),
        model = model.first(),
        maxSteps = maxSteps.first()
    )
}

data class Settings(
    val apiKey: String,
    val baseUrl: String,
    val model: String,
    val maxSteps: Int
)
