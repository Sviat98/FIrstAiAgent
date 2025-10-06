package com.bashkevich.firstaiagent.home

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAIChatParams
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.ChatSettings
import com.bashkevich.firstaiagent.model.LlmResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class HomeViewModel(
    private val openAIClient: OpenAILLMClient
) : BaseViewModel<HomeState, HomeUiEvent, HomeAction>() {

    private val _state = MutableStateFlow(HomeState.initial())
    override val state: StateFlow<HomeState>
        get() = _state.asStateFlow()

    val actions: Flow<HomeAction>
        get() = super.action


    fun onEvent(uiEvent: HomeUiEvent) {
        // some feature-specific logic
        when (uiEvent) {
            is HomeUiEvent.SendToLlm -> {
                sendToLlm(uiEvent.input)
            }
            is HomeUiEvent.ClearHistory -> {
                clearHistory()
            }
            is HomeUiEvent.SelectTemperature -> {
                selectTemperature(uiEvent.temperature)
            }
        }
    }

    private fun selectTemperature(temperature: Double) {
        reduceState { oldState -> oldState.copy(temperature = temperature) }
    }

    private fun clearHistory() {
        reduceState { oldState -> oldState.copy(messages = emptyList()) }
    }



    private fun sendToLlm(input: String) {
        viewModelScope.launch {
            val newUserMessage = ChatMessage.User(input)

            val messagesWithNewUserMessage = state.value.messages.toMutableList()

            messagesWithNewUserMessage.add(newUserMessage)

            reduceState { oldState ->
                oldState.copy(
                    input = TextFieldState(""),
                    isResponseLoading = true,
                    messages = messagesWithNewUserMessage.toList()
                )
            }

            val temperature = state.value.temperature

            val prompt =
                prompt(
                    id = "temperature-testing",
                    params = OpenAIChatParams(temperature = temperature)
                ) {
                    system(ChatSettings.systemPrompt)
                    val state = state.value
                    state.messages.forEach { message ->
                        when (message) {
                            is ChatMessage.User -> user(message.content)
                            is ChatMessage.Assistant -> assistant(message.content)
                            else -> {}
                        }
                    }
                }

            val responseContent = openAIClient.execute(
                prompt = prompt, model = OpenAIModels.Chat.GPT4_1,
            ).joinToString("") { response -> response.content }

            val newAssistantMessage =  if (responseContent.startsWith(ChatSettings.successfulAnswerStart)){
                val llmResponseString = responseContent.replace(ChatSettings.successfulAnswerStart,"")
                val llmResponse = Json.decodeFromString<LlmResponse>(llmResponseString)
                ChatMessage.StructuredResponse(llmResponse)
            }else{
                ChatMessage.Assistant(responseContent)
            }

            val messagesWithNewAssistantMessage = state.value.messages.toMutableList()

            messagesWithNewAssistantMessage.add(newAssistantMessage)

            reduceState { oldState ->
                oldState.copy(
                    isResponseLoading = false,
                    messages = messagesWithNewAssistantMessage.toList()
                )
            }
        }
    }

    private fun reduceState(reducer: (HomeState) -> HomeState) {
        _state.update(reducer)
    }

}