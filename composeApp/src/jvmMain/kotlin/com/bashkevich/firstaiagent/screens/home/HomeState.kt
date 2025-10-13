package com.bashkevich.firstaiagent.screens.home

import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.llm.LLModel
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import com.bashkevich.firstaiagent.model.ChainOfThoughtsStrategy
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.straightForwardStrategy

import com.bashkevich.firstaiagent.mvi.UiAction
import com.bashkevich.firstaiagent.mvi.UiEvent
import com.bashkevich.firstaiagent.mvi.UiState

@Immutable
sealed class HomeUiEvent : UiEvent {
    class SendToLlm(val input: String): HomeUiEvent()
    class SelectLlmModel(val llmModel: LLModel): HomeUiEvent()
    class SelectTemperature(val temperature: Double): HomeUiEvent()
    class SelectChainOfThoughtsStrategy(val chainOfThoughtsStrategy: ChainOfThoughtsStrategy): HomeUiEvent()
    object ClearHistory: HomeUiEvent()
}

@Immutable
data class HomeState(
    val input: TextFieldState,
    val llmModel: LLModel,
    val temperature: Double,
    val chainOfThoughtsStrategy: ChainOfThoughtsStrategy,
    val isResponseLoading: Boolean,
    val messages: List<ChatMessage>
) : UiState {
    companion object {
        fun initial() = HomeState(
            input = TextFieldState(""),
            llmModel = OpenAIModels.CostOptimized.GPT4_1Mini,
            temperature = 0.3,
            chainOfThoughtsStrategy = straightForwardStrategy,
            isResponseLoading = false,
            messages = emptyList()
        )
    }
}

@Immutable
sealed class HomeAction : UiAction {

}