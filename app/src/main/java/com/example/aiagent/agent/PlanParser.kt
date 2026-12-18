package com.example.aiagent.agent

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Action(
    val type: String,
    val x: Int? = null,
    val y: Int? = null,
    val x2: Int? = null,
    val y2: Int? = null,
    val text: String? = null,
    val packageName: String? = null,
    val reason: String? = null
)

@Serializable
data class Plan(val action: Action)

object PlanParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parse(raw: String): Plan {
        val cleaned = raw.trim()
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```").trim()
        return json.decodeFromString(Plan.serializer(), cleaned)
    }
}
