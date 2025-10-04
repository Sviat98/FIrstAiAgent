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

class HomeViewModel : BaseViewModel<HomeState, HomeUiEvent, HomeAction>() {

    private val _state = MutableStateFlow(HomeState.initial())
    override val state: StateFlow<HomeState>
        get() = _state.asStateFlow()

    val actions: Flow<HomeAction>
        get() = super.action

    init {
        val firstMessage =
            ChatMessage.Assistant(ChatSettings.firstMessage)

        val messages = state.value.messages.toMutableList()

        messages.add(firstMessage)

        reduceState { oldState -> oldState.copy(messages = messages.toList()) }
    }

    fun onEvent(uiEvent: HomeUiEvent) {
        // some feature-specific logic
        when (uiEvent) {
            is HomeUiEvent.SendToLlm -> {
                sendToLlm(uiEvent.input)
            }
        }
    }

    private fun sendToLlm(input: String) {
        viewModelScope.launch {
            val openAiApiKey = System.getenv("OPENAI_API_KEY")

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

            val prompt =
                prompt(
                    id = "smartphone-consultant",
                    params = OpenAIChatParams(stop = listOf(ChatSettings.stopSign), temperature = 0.7)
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

            val openAIClient = OpenAILLMClient(openAiApiKey)

            val responseContent = openAIClient.execute(
                prompt = prompt, model = OpenAIModels.Chat.GPT4o,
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