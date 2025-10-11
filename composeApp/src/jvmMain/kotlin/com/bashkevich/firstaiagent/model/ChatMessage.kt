package com.bashkevich.firstaiagent.model

import com.bashkevich.firstaiagent.model.concept.ConceptList
import com.bashkevich.firstaiagent.model.smartphone.SmartphoneComparisonResponse

sealed interface ChatMessage {
    data class User(val content: String) : ChatMessage
    data class Assistant(val content: String) : ChatMessage
    data class AssistantWithTokens(
        val content: String,
        val inputTokens: Int,
        val outputTokens: Int
    ) : ChatMessage

    data class StructuredResponse(val llmResponse: LlmResponse) : ChatMessage

    data class ConceptRetrieveResult(
        val conceptList: ConceptList,
        val initialInputTokens: Int,
        val inputTokens: Int,
        val outputTokens: Int
    ) :
        ChatMessage

    data class SmartphoneAnalysisResult(val smartphoneComparisonResponse: SmartphoneComparisonResponse) :
        ChatMessage
}