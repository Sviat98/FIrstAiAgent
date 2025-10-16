package com.bashkevich.firstaiagent.screens.home

import ai.koog.prompt.executor.clients.openai.OpenAIModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.TextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bashkevich.firstaiagent.components.LlmModelCombobox
import com.bashkevich.firstaiagent.components.message.SimpleChatMessage
import com.bashkevich.firstaiagent.components.message.SmartphoneAnalysisChatMessage
import com.bashkevich.firstaiagent.components.message.StructuredResponseChatMessage
import com.bashkevich.firstaiagent.components.TemperatureCombobox
import com.bashkevich.firstaiagent.components.message.ConceptListChatMessage
import com.bashkevich.firstaiagent.components.message.MatchListChatMessage
import com.bashkevich.firstaiagent.components.message.SimpleChatWithTokensMessage
import com.bashkevich.firstaiagent.components.message.TournamentItemChatMessage
import com.bashkevich.firstaiagent.components.message.TournamentListChatMessage
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.stepByStepStrategy
import com.bashkevich.firstaiagent.model.straightForwardStrategy

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.actions.collect { action ->
        }
    }

    Column(
        modifier = Modifier
            //.background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val llmModels = listOf(
                OpenAIModels.CostOptimized.GPT4oMini,
                OpenAIModels.Chat.GPT4o,
                OpenAIModels.CostOptimized.GPT4_1Nano,
                OpenAIModels.CostOptimized.GPT4_1Mini,
                OpenAIModels.Chat.GPT4_1,
                OpenAIModels.Chat.GPT5
            )
            val llmModel = state.llmModel
            Text(
                text = "Model:",
            )
            LlmModelCombobox(
                llmModelOptions = llmModels,
                currentLlmModel = llmModel,
                onLlmModelChange = { model -> viewModel.onEvent(HomeUiEvent.SelectLlmModel(model)) }
            )
            val temperatures = listOf(0.0, 0.3, 0.7, 1.0, 1.2)
            Text(
                text = "Temperature:",
            )
            TemperatureCombobox(
                temperatureOptions = temperatures,
                currentTemperature = state.temperature,
                enabled = llmModel != OpenAIModels.Chat.GPT5,
                onTemperatureChange = { temp -> viewModel.onEvent(HomeUiEvent.SelectTemperature(temp)) }
            )
        }

        val chainOfThoughtsStrategyOptions = listOf(straightForwardStrategy,stepByStepStrategy)
//        ChainOfThoughtsCombobox(
//            chainOfThoughtsStrategyOptions = chainOfThoughtsStrategyOptions,
//            currentChainOfThoughtsStrategy = state.chainOfThoughtsStrategy,
//            onChainOfThoughtsStrategyChange = { strategy -> viewModel.onEvent(HomeUiEvent.SelectChainOfThoughtsStrategy(strategy)) }
//        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextField(
                modifier = Modifier.fillMaxWidth().heightIn(max = 256.dp).padding(horizontal = 64.dp),
                state = state.input,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(onClick = { viewModel.onEvent(HomeUiEvent.SendToLlm(state.input.text.toString())) }) {
                Text("Send")
            }
            Button(onClick = { viewModel.onEvent(HomeUiEvent.ClearHistory) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    tint = Color.White,
                    contentDescription = "Clear history"
                )
            }
        }
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            state.messages.forEach { message ->
                when (message) {
                    is ChatMessage.User -> {
                        SimpleChatMessage(
                            modifier = Modifier.background(Color.Blue).padding(8.dp),
                            message = message.content,
                            textColor = Color.White
                        )
                    }

                    is ChatMessage.Assistant -> {
                        SimpleChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            message = message.content,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.AssistantWithTokens -> {
                        SimpleChatWithTokensMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            message = message,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.StructuredResponse -> {
                        StructuredResponseChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            llmResponse = message.llmResponse,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.SmartphoneAnalysisResult->{
                        SmartphoneAnalysisChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            smartphoneComparisonResponse = message.smartphoneComparisonResponse,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.ConceptRetrieveResult->{
                        ConceptListChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            message = message,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.TournamentList->{
                        TournamentListChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            tournaments = message.tournaments,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.TournamentItem->{
                        TournamentItemChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            tournament = message.tournament,
                            textColor = Color.Black
                        )
                    }
                    is ChatMessage.MatchList->{
                        MatchListChatMessage(
                            modifier = Modifier.background(Color.LightGray).padding(8.dp),
                            matches = message.matches,
                            textColor = Color.Black
                        )
                    }
                }
            }
            if (state.isResponseLoading) {
                Text("Waiting for response...")
            }
        }

    }
}