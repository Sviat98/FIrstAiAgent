package com.bashkevich.firstaiagent.home

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import com.bashkevich.firstaiagent.model.LlmResponse
import com.bashkevich.firstaiagent.model.SAMPLE_RESPONSE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class HomeViewModel : BaseViewModel<HomeState, HomeUiEvent, HomeAction>() {

    private val _state = MutableStateFlow(HomeState.initial())
    override val state: StateFlow<HomeState>
        get() = _state.asStateFlow()

    val actions: Flow<HomeAction>
        get() = super.action

    fun onEvent(uiEvent: HomeUiEvent) {
        // some feature-specific logic
        when(uiEvent){
            is HomeUiEvent.SendToLlm-> {
                sendToLlm(uiEvent.input)
            }
        }
    }

    private fun sendToLlm(input: String) {
        viewModelScope.launch {
            val openAiApiKey = System.getenv("OPENAI_API_KEY")

            val prompt = prompt("structured response") {
                system("You know answers to all questions.")

                user(input)

                user("Always answer in form of this JSON: ${Json.encodeToString(SAMPLE_RESPONSE)}")
            }

            val openAIClient = OpenAILLMClient(openAiApiKey)

            reduceState { oldState -> oldState.copy(input = TextFieldState(""), question = input, isResponseLoading = true) }
            val result = openAIClient.execute(
                prompt = prompt, model = OpenAIModels.Chat.GPT4o
            ).joinToString("") { response -> response.content }

            val llmResponse = Json.decodeFromString<LlmResponse>(result)
            reduceState { oldState -> oldState.copy( response = llmResponse, isResponseLoading = false) }
        }
    }

    private fun reduceState(reducer: (HomeState) -> HomeState) {
        _state.update(reducer)
    }

}