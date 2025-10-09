package com.bashkevich.firstaiagent.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bashkevich.firstaiagent.model.LlmResponse
import com.bashkevich.firstaiagent.model.SmartphoneComparisonResponse
import com.bashkevich.firstaiagent.model.SmartphoneItemAnalysis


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
fun StructuredResponseChatMessage(
    modifier: Modifier = Modifier,
    llmResponse: LlmResponse,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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

@Composable
fun SmartphoneItemResponseChatMessage(
    modifier: Modifier = Modifier,
    smartphoneItem: SmartphoneItemAnalysis,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = smartphoneItem.title, fontWeight = FontWeight.Bold, color = textColor)
        Text(
            text = """Достоинства:
            |${smartphoneItem.pros.joinToString("\n") { "- $it" }}
        """.trimMargin(), color = textColor
        )
        Text(
            text = """Недостатки:
            |${smartphoneItem.cons.joinToString("\n") { "- $it" }}
            """.trimMargin(), color = textColor
        )

    }
}

@Composable
fun SmartphoneAnalysisChatMessage(
    modifier: Modifier = Modifier,
    smartphoneComparisonResponse: SmartphoneComparisonResponse,
    textColor: Color
) {
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        smartphoneComparisonResponse.smartphoneItems.forEach { item ->
            SmartphoneItemResponseChatMessage(
                smartphoneItem = item,
                textColor = textColor
            )
        }
        Text(
            text = """Вывод:
            |${smartphoneComparisonResponse.conclusion}
        """.trimMargin(), color = textColor
        )
    }
}