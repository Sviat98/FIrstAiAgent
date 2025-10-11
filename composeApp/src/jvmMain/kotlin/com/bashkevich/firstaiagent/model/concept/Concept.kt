package com.bashkevich.firstaiagent.model.concept

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@LLMDescription("Список найденных понятий и их определений")
data class ConceptList(
    @property:LLMDescription("Список найденных понятий и их определений")
    @SerialName("concepts")
    val concepts: List<Concept>
)

@Serializable
@LLMDescription("Описание понятия")
data class Concept(
    @property:LLMDescription("Само понятие")
    val title: String,
    @property:LLMDescription("Определение понятия")
    val definition: String,
)

val exampleConcepts = listOf(
    ConceptList(
        listOf(
            Concept("Офсайд", "Ситуация, когда мяч оказывается в положении вне игры"),
            Concept("Пенальти", "Штрафной удар, пробиваемый с 11 расстояния 11 метров")
        )
    )
)
