package com.example.aiagent.agent

import android.content.Context
import com.example.aiagent.data.Prefs
import com.example.aiagent.llm.ChatMessage
import com.example.aiagent.llm.LlmClient
import com.example.aiagent.service.AgentAccessibilityService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class AgentLoop(
    private val context: Context,
    private val prefs: Prefs,
    private val llm: LlmClient,
    private val onLog: (String) -> Unit
) {
    private val systemPrompt = """
Ты — агент управления Android-устройством. Ты видишь дамп UI-дерева и выбираешь ОДНО действие за шаг.
Отвечай ТОЛЬКО валидным JSON без пояснений:
{"action":{"type":"click","x":540,"y":1200,"reason":"..."}}
Доступные type:
- click (x,y)
- swipe (x,y,x2,y2)
- setText (text) — вводит текст в текущее сфокусированное поле
- openApp (packageName)
- readScreen — запросить свежий дамп
- done — задача выполнена
- ask (text) — если не хватает информации, спросить пользователя
Правила: координаты бери из дампа; если поле не в фокусе — сначала click по нему; не выдумывай координаты.
""".trimIndent()

    suspend fun run(task: String) = withContext(Dispatchers.IO) {
        val settings = prefs.snapshot()
        val service = AgentAccessibilityService.instance
        if (service == null) {
            onLog("❌ Служба доступности не включена. Настройки → Специальные возможности → AI Agent.")
            return@withContext
        }
        val history = mutableListOf(ChatMessage("system", systemPrompt))
        history += ChatMessage("user", "Задача: $task")

        for (step in 1..settings.maxSteps) {
            val screen = service.readScreen()
            onLog("── Шаг $step ──\n$screen")
            history += ChatMessage("user", "Текущий экран:\n$screen\nЧто делать?")

            val raw = try {
                llm.chat(settings, history)
            } catch (e: Exception) {
                onLog("❌ Ошибка LLM: ${e.message}")
                return@withContext
            }
            history += ChatMessage("assistant", raw)
            onLog("🤖 $raw")

            val action = try {
                PlanParser.parse(raw).action
            } catch (e: Exception) {
                onLog("❌ Не смог разобрать план: ${e.message}")
                return@withContext
            }

            when (action.type) {
                "done" -> { onLog("✅ Готово: ${action.reason ?: ""}"); return@withContext }
                "ask" -> { onLog("❓ ${action.text}"); return@withContext }
                "click" -> {
                    val x = action.x ?: 0; val y = action.y ?: 0
                    service.click(x, y) { ok -> onLog(if (ok) "👆 click($x,$y)" else "⚠️ click отменён") }
                }
                "swipe" -> {
                    service.swipe(action.x ?: 0, action.y ?: 0, action.x2 ?: 0, action.y2 ?: 0) { ok ->
                        onLog(if (ok) "👉 swipe" else "⚠️ swipe отменён")
                    }
                }
                "setText" -> {
                    val ok = service.setTextOnFocused(action.text ?: "")
                    onLog(if (ok) "⌨️ текст введён" else "⚠️ не нашёл сфокусированное поле")
                }
                "openApp" -> {
                    val ok = service.openApp(action.packageName ?: "")
                    onLog(if (ok) "📱 открыл ${action.packageName}" else "⚠️ приложение не найдено")
                }
                "readScreen" -> onLog("🔄 обновляю экран")
                else -> onLog("⚠️ неизвестное действие: ${action.type}")
            }
            delay(600)
        }
        onLog("⏹ Лимит шагов (${settings.maxSteps}) исчерпан.")
    }
}
