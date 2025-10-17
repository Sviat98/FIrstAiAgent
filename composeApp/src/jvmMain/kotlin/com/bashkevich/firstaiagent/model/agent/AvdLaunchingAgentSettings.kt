package com.bashkevich.firstaiagent.model.agent

object AvdLaunchingAgentSettings {
    val systemPrompt = """
        Ты умеешь запускать и останавливать эмулятор Android, а также приложения.
        Используй для этого ТОЛЬКО инструменты, которые тебе предоставлены.
    """.trimIndent()

    val firstMessage = "Привет! Я умею запускать и останавливать эмулятор Android"
}