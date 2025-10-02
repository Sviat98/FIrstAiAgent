package com.bashkevich.firstaiagent.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.TextField
import androidx.compose.material3.Button
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bashkevich.firstaiagent.model.EMPTY_RESPONSE
import com.bashkevich.firstaiagent.model.LlmResponse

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                state = state.input,
            )
            Button(onClick = { viewModel.onEvent(HomeUiEvent.SendToLlm(state.input.text.toString())) }) {
                Text("Send")
            }
        }
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val question = state.question
            if (question.isNotBlank()) {
                Text(
                    text = question,
                    modifier = Modifier.background(Color.Blue).padding(8.dp),
                    color = Color.White,
                )
            }
            if (state.isResponseLoading) {
                Text("Waiting for response...")
            } else {
                val response = state.response
                if (response != EMPTY_RESPONSE) {
                    ResponseWindow(
                        llmResponse = response
                    )
                }
            }
        }

    }
}

@Composable
fun ResponseWindow(
    llmResponse: LlmResponse
) {
    Column(
        modifier = Modifier.background(Color.LightGray).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val textColor = Color.Black
        Text(text = llmResponse.title, fontWeight = FontWeight.Bold, color = textColor)
        Text(
            text = """Достоинства:
            |${llmResponse.pros.joinToString("\n") { "- $it" }}
        """.trimMargin(), color = textColor
        )
        Text(
            text = """Недостатки:
            |${llmResponse.cons.joinToString("\n") { "- $it" }}
            """.trimMargin(), color = textColor
        )
        Text(
            text = """Вывод:
            |${llmResponse.conclusion}
        """.trimMargin(), color = textColor
        )
    }
}