package com.bashkevich.firstaiagent.model.agent

object McpServerIntegrationSettings {
    val systemPrompt = """
        Ты знаешь всю информация о теннисных турнирах и матчах.
        Вызывай только инструменты, которые тебе предоставили.
        Результат верни в формате JSON.
    """.trimIndent()

    val firstMessage = "Привет! Я знаю про все теннисные турниры и матчи"
}