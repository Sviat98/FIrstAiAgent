package com.bashkevich.firstaiagent.model.agent

import com.bashkevich.firstaiagent.model.smartphone.exampleSmartphones
import kotlinx.serialization.json.Json

object SmartphoneComparisonSettings {
    val systemPrompt = """Ты отлично разбираешься в современных смартфонах.
        |Тебе будет приходить вот такой список смартфонов в формате JSON: ${Json.encodeToString(
        exampleSmartphones.first())}.
        |Тебе нужно будет проанализировать каждое наименование в этом списке, достоинства и недостатки.
        |На основании этих данных дай ответ покупателю, какой смартфон лучше всего приобрести и почему.
        |Ответ давай только на русском языке.
    """.trimMargin()
}