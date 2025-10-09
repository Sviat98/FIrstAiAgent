package com.bashkevich.firstaiagent.home

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAIChatParams
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.structure.executeStructured
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import com.bashkevich.firstaiagent.model.ChainOfThoughtsStrategy
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.ChatSettings
import com.bashkevich.firstaiagent.model.SmartphoneComparisonResponse
import com.bashkevich.firstaiagent.model.SmartphoneComparisonSettings
import com.bashkevich.firstaiagent.model.SmartphoneResponseList
import com.bashkevich.firstaiagent.model.SmartphoneShopAssistantSettings
import com.bashkevich.firstaiagent.model.exampleSmartphones
import com.bashkevich.firstaiagent.model.sampleSmartphoneComparison
import com.bashkevich.firstaiagent.model.sampleSmartphoneComparisonResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class HomeViewModel(
    private val openAIPromptExecutor: PromptExecutor
) : BaseViewModel<HomeState, HomeUiEvent, HomeAction>() {

    private val _state = MutableStateFlow(HomeState.initial())
    override val state: StateFlow<HomeState>
        get() = _state.asStateFlow()

    val actions: Flow<HomeAction>
        get() = super.action

    init {
        val firstMessage = ChatMessage.Assistant(ChatSettings.firstSmartphoneAssistantMessage)

        val state = state.value

        val messages = state.messages.toMutableList()

        messages.add(firstMessage)

        reduceState { oldState -> oldState.copy(messages = messages.toList())}
    }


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

            val smartphoneAssistantPrompt =
                prompt(
                    id = "smartphone-shop-assistant",
                    params = OpenAIChatParams(temperature = temperature)
                ) {
                    system(SmartphoneShopAssistantSettings.systemPrompt)
                    val state = state.value
                    state.messages.forEach { message ->
                        when (message) {
                            is ChatMessage.User -> user(message.content)
                            else -> {}
                        }
                    }
                }

            val smartphoneItemsResponse = openAIPromptExecutor.executeStructured<SmartphoneResponseList>(
                prompt = smartphoneAssistantPrompt,
                model = llmModel,
                examples = exampleSmartphones,
            ).map { it.structure }.getOrDefault(exampleSmartphones.first())


            val smartphoneComparatorPrompt =
                prompt(
                    id = "smartphone-comparison",
                    params = OpenAIChatParams(temperature = temperature)
                ) {
                    system(SmartphoneComparisonSettings.systemPrompt)
                    user(Json.encodeToString(smartphoneItemsResponse))
                    val state = state.value
                    state.messages.forEach { message ->
                        when (message) {
                            is ChatMessage.User -> user(message.content)
                            else -> {}
                        }
                    }
                }

            val smartphoneAnalysisResponse = openAIPromptExecutor.executeStructured<SmartphoneComparisonResponse>(
                prompt = smartphoneComparatorPrompt,
                model = llmModel,
                examples = sampleSmartphoneComparisonResponse
            ).map { it.structure }.getOrDefault(sampleSmartphoneComparison)

            val comparisonResultMessage = ChatMessage.SmartphoneAnalysisResult(smartphoneAnalysisResponse)

            val messagesWithNewAssistantMessage = state.value.messages.toMutableList()

            messagesWithNewAssistantMessage.add(comparisonResultMessage)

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