package com.bashkevich.firstaiagent.model.smartphone

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Список найденных характиристик смартфонов")
data class SmartphoneResponseList(
    @property:LLMDescription("Список найденных характиристик смартфонов")
    @SerialName("options")
    val options: List<Smartphone>
)

@Serializable
@LLMDescription("Описание модели смартфона")
data class Smartphone(
    @property:LLMDescription("Название смартфона")
    val name: String,
    @property:LLMDescription("Производитель смартфона")
    val manufacturer: String,
    @property:LLMDescription("Ёмкость батареи (в мАч)")
    val batteryPower: Int,
    @property:LLMDescription("Размер экрана (в дюймах)")
    val screenSize: Double,
    @property:LLMDescription("Стоимость смартфона (в $)")
    val cost: Int
)

val exampleSmartphones = listOf(
    SmartphoneResponseList(
        listOf(
            Smartphone("IPhone 15", "Apple", 3400, 6.2, 2000),
            Smartphone("Poco M5", "Xiaomi", 5400, 6.4, 1000)
        )
    )
)
