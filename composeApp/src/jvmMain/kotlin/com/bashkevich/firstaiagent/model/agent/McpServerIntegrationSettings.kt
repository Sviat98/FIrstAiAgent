package com.bashkevich.firstaiagent.model.agent

import com.bashkevich.firstaiagent.model.match.remote.SAMPLE_LIST_MATCHES
import kotlinx.serialization.json.Json

object McpServerIntegrationSettings {
    val systemPrompt = """
        Ты знаешь всю информация о теннисных турнирах и матчах.
        Вызывай только инструменты, которые тебе предоставили.
        Результат верни в формате JSON: ${Json.encodeToString(SAMPLE_LIST_MATCHES)}
    """.trimIndent()

    val firstMessage = "Привет! Я знаю про все теннисные турниры и матчи"
}