package com.bashkevich.firstaiagent.screens.home

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAIChatParams
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.message.Message
import ai.koog.prompt.structure.executeStructured
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import com.bashkevich.firstaiagent.model.ChainOfThoughtsStrategy
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.agent.ConceptRetrieveAgentSettings
import com.bashkevich.firstaiagent.model.agent.SummarisingAgentSettings
import com.bashkevich.firstaiagent.model.agent.tokensForRussianSymbols
import com.bashkevich.firstaiagent.model.concept.ConceptList
import com.bashkevich.firstaiagent.model.concept.exampleConcepts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.launch

class HomeViewModel(
    private val openAIPromptExecutor: PromptExecutor
) : BaseViewModel<HomeState, HomeUiEvent, HomeAction>() {

    private val _state = MutableStateFlow(HomeState.initial())
    override val state: StateFlow<HomeState>
        get() = _state.asStateFlow()

    val actions: Flow<HomeAction>
        get() = super.action

    init {
        showInitialMessage()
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

    private fun showInitialMessage(){
        val firstMessage = ChatMessage.Assistant(ConceptRetrieveAgentSettings.firstMessage)

        val state = state.value

        val messages = state.messages.toMutableList()

        messages.add(firstMessage)

        reduceState { oldState -> oldState.copy(messages = messages.toList()) }
    }

    private fun selectTemperature(temperature: Double) {
        reduceState { oldState -> oldState.copy(temperature = temperature) }
    }

    private fun selectLlmModel(llmModel: LLModel) {
        val state = state.value

        val temperature = if (llmModel == OpenAIModels.Chat.GPT5) 1.0 else state.temperature
        reduceState { oldState -> oldState.copy(llmModel = llmModel, temperature = temperature) }
    }

    private fun selectChainOfThoughtsStrategy(chainOfThoughtsStrategy: ChainOfThoughtsStrategy) {
        reduceState { oldState -> oldState.copy(chainOfThoughtsStrategy = chainOfThoughtsStrategy) }
    }

    private fun clearHistory() {
        reduceState { oldState -> oldState.copy(messages = emptyList()) }
        showInitialMessage()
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

            var userInputPrompt = ""

            val sentences = Regex("[^.!?]+[.!?]+").findAll(input).map { it.value }.toList()

            val totalInputTokens = input.length.tokensForRussianSymbols()

            println("totalInputTokens: $totalInputTokens")

            val maxTokensInChunk = 2000
            var isNeedForSummarizing = false

            if (totalInputTokens > maxTokensInChunk) {
                val chunks = mutableListOf<String>()
                var currentChunk = ""
                isNeedForSummarizing = true

                for (sentence in sentences) {
                    val modifiedSentence = sentence.replace("\n", "").replace("\t", "").trim()
                    val possibleChunk = currentChunk + modifiedSentence
                    val tokensInPossibleChunk = possibleChunk.length.tokensForRussianSymbols()

                    if (tokensInPossibleChunk > maxTokensInChunk) {
                        chunks.add(currentChunk)
                        currentChunk = modifiedSentence
                    } else {
                        currentChunk = possibleChunk
                    }
                }

                if (currentChunk.isNotEmpty()) {
                    chunks.add(currentChunk)
                }

                println(chunks.size)

                for (chunk in chunks) {
                    val summarizeResult = summarizeChunk(chunk)
                    userInputPrompt += summarizeResult.joinToString("") { it.content }
                }
            } else {
                userInputPrompt = input
            }


            val definitionRetrievalPrompt =
                prompt(
                    id = "retrieve-concepts",
                    params = OpenAIChatParams(temperature = temperature)
                ) {
                    system(ConceptRetrieveAgentSettings.systemPrompt)
                    user(userInputPrompt)
                }

            val conceptRetrieveResponse = openAIPromptExecutor.executeStructured<ConceptList>(
                prompt = definitionRetrievalPrompt,
                model = llmModel,
                examples = exampleConcepts
            )

            val inputTokens =
                conceptRetrieveResponse.map { it.message.metaInfo.inputTokensCount }.getOrDefault(0)
                    ?: 0
            val outputTokens = conceptRetrieveResponse.map { it.message.metaInfo.outputTokensCount }
                .getOrDefault(0) ?: 0


            val conceptRetrieveMessage = if (conceptRetrieveResponse.isSuccess) {
                val conceptList = conceptRetrieveResponse.map { it.structure }.getOrNull()!!
                if (conceptList.concepts.isEmpty()) {
                    ChatMessage.AssistantWithTokens(
                        content = "Понятий и определений в данном тексте нет.",
                        inputTokens = inputTokens,
                        outputTokens = outputTokens
                    )
                } else {
                    val initialInputTokens = if(isNeedForSummarizing) totalInputTokens else inputTokens

                    ChatMessage.ConceptRetrieveResult(
                        conceptList = conceptList,
                        initialInputTokens = initialInputTokens,
                        inputTokens = inputTokens,
                        outputTokens = outputTokens
                    )
                }
            } else {
                ChatMessage.AssistantWithTokens(
                    content = "Понятий и определений в данном тексте нет.",
                    inputTokens = inputTokens,
                    outputTokens = outputTokens
                )
            }

            val messagesWithNewAssistantMessage = state.value.messages.toMutableList()

            messagesWithNewAssistantMessage.add(conceptRetrieveMessage)

            reduceState { oldState ->
                oldState.copy(
                    isResponseLoading = false,
                    messages = messagesWithNewAssistantMessage.toList()
                )
            }
        }
    }

    private suspend fun summarizeChunk(chunk: String): List<Message.Response> {
        val temperature = state.value.temperature

        val summaryAssistantPrompt =
            prompt(
                id = "make-summary",
                params = OpenAIChatParams(temperature = temperature, maxTokens = 2500)
            ) {
                system(SummarisingAgentSettings.systemPrompt)
                user(chunk)
            }
        val summaryResponse = openAIPromptExecutor.execute(
            prompt = summaryAssistantPrompt,
            model = OpenAIModels.CostOptimized.GPT4_1Mini,
        )

        return summaryResponse
    }

    private fun reduceState(reducer: (HomeState) -> HomeState) {
        _state.update(reducer)
    }

}