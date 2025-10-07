package com.bashkevich.firstaiagent.model

sealed interface ChatMessage {
    data class User(val content: String): ChatMessage
    data class Assistant(val content: String, val totalOutputTokens: Int, val totalTime: Long): ChatMessage
    data class StructuredResponse(val llmResponse: LlmResponse, val totalOutputTokens: Int, val totalTime: Long): ChatMessage
}