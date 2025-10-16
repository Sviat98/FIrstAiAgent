package com.bashkevich.firstaiagent.model

import com.bashkevich.firstaiagent.model.concept.ConceptList
import com.bashkevich.firstaiagent.model.smartphone.SmartphoneComparisonResponse
import com.bashkevich.firstaiagent.model.tournament.domain.Tournament
import com.bashkevich.tennisscorekeeper.model.match.domain.ShortMatch

sealed interface ChatMessage {
    data class User(val content: String) : ChatMessage
    data class Assistant(val content: String) : ChatMessage
    data class AssistantWithTokens(
        val content: String,
        val inputTokens: Int,
        val outputTokens: Int
    ) : ChatMessage

    data class StructuredResponse(val llmResponse: LlmResponse) : ChatMessage

    data class TournamentList(val tournaments: List<Tournament>) : ChatMessage

    data class TournamentItem(val tournament: Tournament) : ChatMessage
    data class MatchList(val matches: List<ShortMatch>) : ChatMessage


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