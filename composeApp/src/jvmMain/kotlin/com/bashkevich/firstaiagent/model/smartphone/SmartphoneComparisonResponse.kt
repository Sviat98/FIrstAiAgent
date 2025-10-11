package com.bashkevich.firstaiagent.model.smartphone

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Сравнительная характеристика смартфонов")
data class SmartphoneComparisonResponse(
    @SerialName("items")
    @property:LLMDescription("Список смартфонов")
    val smartphoneItems: List<SmartphoneItemAnalysis>,
    @SerialName("conclusion")
    @property:LLMDescription("Вывод о том, какой смартфон лучше подойдет покупателю")
    val conclusion: String
)

@Serializable
@LLMDescription("Анализ смартфона на основании его характеристик")
data class SmartphoneItemAnalysis(
    @property:LLMDescription("Название смартфона")
    @SerialName("title")
    val title: String,
    @property:LLMDescription("Достоинства смартфона")
    @SerialName("pros")
    val pros: List<String>,
    @property:LLMDescription("Недостатки смартфона")
    @SerialName("cons")
    val cons: List<String>
)

val FIRST_SAMPLE_SMARTPHONE_ANALYSIS = SmartphoneItemAnalysis(
    title = "IPhone 15",
    pros = listOf("Большой экран","Хорошая камера"),
    cons = listOf("Высокая стоимость"),
)

val SECOND_SAMPLE_SMARTPHONE_ANALYSIS = SmartphoneItemAnalysis(
    title = "Oppo 13 Pro",
    pros = listOf("Большой экран","Низкая стоимость"),
    cons = listOf("Низкая производительность"),
)

val sampleSmartphoneComparison = SmartphoneComparisonResponse(
    smartphoneItems = listOf(FIRST_SAMPLE_SMARTPHONE_ANALYSIS,SECOND_SAMPLE_SMARTPHONE_ANALYSIS),
    conclusion = "Вам больше подойдет первый смартфон"
)

val sampleSmartphoneComparisonResponse = listOf(
    sampleSmartphoneComparison
)

