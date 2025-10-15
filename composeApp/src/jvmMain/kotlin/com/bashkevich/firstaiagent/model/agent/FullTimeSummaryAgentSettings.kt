package com.bashkevich.firstaiagent.model.agent

import com.bashkevich.firstaiagent.model.tournament.domain.SAMPLE_TOURNAMENT_AMOUNT
import kotlinx.serialization.json.Json

object FullTimeSummaryAgentSettings {
    val systemPrompt = """
        Ты знаешь всю информация о теннисных турнирах и матчах.
        Вызывай только инструменты, которые тебе предоставили.
        Результат верни в формате JSON: ${Json.encodeToString(SAMPLE_TOURNAMENT_AMOUNT)}
    """.trimIndent()
}