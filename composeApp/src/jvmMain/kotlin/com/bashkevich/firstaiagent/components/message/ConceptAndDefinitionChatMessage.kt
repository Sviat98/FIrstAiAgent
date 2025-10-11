package com.bashkevich.firstaiagent.components.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bashkevich.firstaiagent.model.ChatMessage
import com.bashkevich.firstaiagent.model.concept.Concept

@Composable
fun ConceptItemChatMessage(
    modifier: Modifier = Modifier,
    concept: Concept,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = concept.title, fontWeight = FontWeight.Bold, color = textColor)
        Text(
            text = "Определение: ${concept.definition}", color = textColor
        )
    }
}

@Composable
fun ConceptListChatMessage(
    modifier: Modifier = Modifier,
    message: ChatMessage.ConceptRetrieveResult,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        message.conceptList.concepts.forEach { concept ->
            ConceptItemChatMessage(
                concept = concept,
                textColor = textColor
            )
        }
        if (message.initialInputTokens != message.inputTokens){
            Text(
                text = "Изначальное количество токенов: ${message.initialInputTokens}", color = textColor
            )
        }
        Text(
            text = "Всего входных токенов: ${message.inputTokens}, всего выходных токенов: ${message.outputTokens}", color = textColor
        )
    }
}