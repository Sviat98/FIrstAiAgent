package com.bashkevich.firstaiagent.components.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bashkevich.firstaiagent.model.smartphone.SmartphoneComparisonResponse
import com.bashkevich.firstaiagent.model.smartphone.SmartphoneItemAnalysis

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