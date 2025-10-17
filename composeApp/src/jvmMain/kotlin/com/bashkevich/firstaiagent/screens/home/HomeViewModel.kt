package com.bashkevich.firstaiagent.screens.home

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.tools
import ai.koog.agents.mcp.McpToolRegistryProvider
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAIChatParams
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.message.Message
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import com.bashkevich.firstaiagent.model.ChainOfThoughtsStrategy
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.agent.AvdLaunchingAgentSettings
import com.bashkevich.firstaiagent.model.agent.FullTimeSummaryAgentSettings
import com.bashkevich.firstaiagent.model.agent.SummarisingAgentSettings
import com.bashkevich.firstaiagent.model.tool.AvdToolSet
import com.bashkevich.firstaiagent.model.tournament.domain.TournamentAmountDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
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
        showInitialMessage()
    }

    private fun launchSummaryAgent() {
        viewModelScope.launch {

            val toolRegistry = McpToolRegistryProvider.fromTransport(
                transport = McpToolRegistryProvider.defaultSseTransport(
                    "http://localhost:8080/sse"
                )
            )


            while (isActive) {
                // Create the agent
                val agent = AIAgent(
                    executor = openAIPromptExecutor,
                    systemPrompt = FullTimeSummaryAgentSettings.systemPrompt,
                    llmModel = OpenAIModels.CostOptimized.GPT4oMini,
                    toolRegistry = toolRegistry,
                )

                val result = agent.run("Сколько турниров сейчас всего?")

                val state = state.value

                val tournamentAmountDto = Json.decodeFromString<TournamentAmountDto>(result)

                val messages = state.messages.toMutableList()

                messages.add(ChatMessage.Assistant("Всего турниров: ${tournamentAmountDto.totalTournaments}"))

                reduceState { oldState -> oldState.copy(messages = messages.toList()) }
                delay(3_600_000)
            }
        }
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

    private fun showInitialMessage() {
        val firstMessage = ChatMessage.Assistant(AvdLaunchingAgentSettings.firstMessage)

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

            val prompt = prompt("avd-launcher", OpenAIChatParams(temperature =
            temperature)){
                system(AvdLaunchingAgentSettings.systemPrompt)
                user(input)
            }

            val toolRegistry = ToolRegistry{
                tools(AvdToolSet())
            }

//            val toolRegistry = McpToolRegistryProvider.fromTransport(
//                transport = McpToolRegistryProvider.defaultSseTransport(
//                    "http://localhost:8080/sse"
//                )
//            )
//
//            // Create the agent
            val agent = AIAgent(
                executor = openAIPromptExecutor,
                systemPrompt = AvdLaunchingAgentSettings.systemPrompt,
                llmModel = llmModel,
                temperature = temperature,
                toolRegistry = toolRegistry,
            )

            val result = agent.run(input)

            println(result);

//            val tournamentList = Json.decodeFromString<TournamentListDto>(result).tournaments.map {
//                it.toDomain()
//            }

//            val mcpIntegrationResponse = openAIPromptExecutor.execute(
//                prompt = mcpIntegrationPrompt,
//                model = llmModel,
//                tools = toolRegistry
//            ).joinToString("") { it.content }

            //val newAssistantMessage  = ChatMessage.TournamentList(tournamentList)

            val newAssistantMessage = when {
//                result.contains("total_tournaments") -> {
//                    val tournamentAmountDto = Json.decodeFromString<TournamentAmountDto>(result)
//                    ChatMessage.Assistant("Всего турниров: ${tournamentAmountDto.totalTournaments}")
//                }
//                result.contains("matches") -> {
//                    val matches = Json.decodeFromString<MatchListDto>(result).matches.map { it.toDomain() }
//                    ChatMessage.MatchList(matches)
//                }
//                result.startsWith('{')->{
//                    val newTournamentDto = Json.decodeFromString<TournamentDto>(result)
//                    val newTournament = newTournamentDto.toDomain()
//
//                    ChatMessage.TournamentItem(newTournament)
//                }

                else -> {
                    ChatMessage.Assistant(result)

                }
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