package com.bashkevich.firstaiagent.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.LlmResponse


@Composable
fun SimpleChatMessage(
    modifier: Modifier = Modifier,
    message: String,
    textColor: Color
) {
    Text(
        text = message,
        modifier = Modifier.then(modifier).padding(8.dp),
        color = textColor,
    )
}

@Composable
fun AssistantChatMessage(
    modifier: Modifier = Modifier,
    message: ChatMessage.Assistant,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = message.content,
            color = textColor,
        )
        Text(
            text = "Total output tokens: ${message.totalOutputTokens}, total time: ${message.totalTime.toDouble() / 1000} s",
            color = textColor,
        )
    }

}


@Composable
fun StructuredResponseChatMessage(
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