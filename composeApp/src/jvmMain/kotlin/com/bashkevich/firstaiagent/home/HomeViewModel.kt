package com.bashkevich.firstaiagent.home

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAIChatParams
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.llm.LLModel
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import com.bashkevich.firstaiagent.model.ChainOfThoughtsStrategy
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
            is HomeUiEvent.SelectLlmModel -> {
                selectLlmModel(uiEvent.llmModel)
            }
            is HomeUiEvent.SelectTemperature -> {
                selectTemperature(uiEvent.temperature)
            }
            is HomeUiEvent.SelectChainOfThoughtsStrategy -> {
                selectChainOfThoughtsStrategy(uiEvent.chainOfThoughtsStrategy)
            }
        }
    }

    private fun selectTemperature(temperature: Double) {
        reduceState { oldState -> oldState.copy(temperature = temperature) }
    }

    private fun selectLlmModel(llmModel: LLModel) {
        val state = state.value

        val temperature = if (llmModel== OpenAIModels.Chat.GPT5) 1.0 else state.temperature
        reduceState { oldState -> oldState.copy(llmModel = llmModel, temperature = temperature) }
    }

    private fun selectChainOfThoughtsStrategy(chainOfThoughtsStrategy: ChainOfThoughtsStrategy) {
        reduceState { oldState -> oldState.copy(chainOfThoughtsStrategy = chainOfThoughtsStrategy) }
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

            val llmModel = state.value.llmModel

            val temperature = state.value.temperature

            val chainOfThoughtsStrategy = state.value.chainOfThoughtsStrategy

            val prompt =
                prompt(
                    id = "chain_of_thoughts",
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
                    user(chainOfThoughtsStrategy.prompt)
                }


            var totalOutputTokens = 0
            var responseContent = ""

            val startTime = System.currentTimeMillis()
            openAIClient.execute(
                prompt = prompt, model = llmModel,
            ).map{ response ->
                totalOutputTokens+=response.metaInfo.outputTokensCount ?: 0
                responseContent += response.content
            }

            val endTime = System.currentTimeMillis()

            val totalTime = endTime-startTime

            val newAssistantMessage =  if (responseContent.startsWith(ChatSettings.successfulAnswerStart)){
                val llmResponseString = responseContent.replace(ChatSettings.successfulAnswerStart,"")
                val llmResponse = Json.decodeFromString<LlmResponse>(llmResponseString)
                ChatMessage.StructuredResponse(llmResponse = llmResponse, totalOutputTokens = totalOutputTokens, totalTime = totalTime )
            }else{
                ChatMessage.Assistant(content = responseContent, totalOutputTokens = totalOutputTokens, totalTime = totalTime)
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