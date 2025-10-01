package com.bashkevich.firstaiagent.home

import ai.koog.agents.core.agent.AIAgent
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.llms.all.simpleOpenAIExecutor
import ai.koog.prompt.executor.model.PromptExecutor
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.launch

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
            val executor: PromptExecutor = simpleOpenAIExecutor(openAiApiKey)


            // Create the runner
            val agent = AIAgent(
                executor = executor,
                systemPrompt = "You know answers to all questions.",
                llmModel = OpenAIModels.Chat.GPT4o,
            )
            reduceState { oldState -> oldState.copy(input = TextFieldState(""), question = input, isResponseLoading = true) }
            val result = agent.run(input)
            reduceState { oldState -> oldState.copy( response = result, isResponseLoading = false) }
        }
    }

    private fun reduceState(reducer: (HomeState) -> HomeState) {
        _state.update(reducer)
    }

}