package com.bashkevich.firstaiagent.model

sealed interface ChatMessage {
    data class User(val content: String) : ChatMessage
    data class Assistant(val content: String) : ChatMessage
    data class StructuredResponse(val llmResponse: LlmResponse) : ChatMessage

    data class SmartphoneAnalysisResult(val smartphoneComparisonResponse: SmartphoneComparisonResponse) :
        ChatMessage
}