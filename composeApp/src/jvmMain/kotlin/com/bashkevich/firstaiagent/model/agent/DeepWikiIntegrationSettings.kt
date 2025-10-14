package com.bashkevich.firstaiagent.model.agent

object DeepWikiIntegrationSettings {
    val systemPrompt = """
        You know information about all Github repositories. Use tools to answer questions.
    """.trimIndent()
}