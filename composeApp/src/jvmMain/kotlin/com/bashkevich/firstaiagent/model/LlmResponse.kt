package com.bashkevich.firstaiagent.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ResponseList(
    @SerialName("options")
    val options: List<LlmResponse>
)
@Serializable
data class LlmResponse(
    @SerialName("title")
    val title: String,
    @SerialName("pros")
    val pros: List<String>,
    @SerialName("cons")
    val cons: List<String>,
    @SerialName("conclusion")
    val conclusion: String,
)

val SAMPLE_RESPONSE = LlmResponse(
    title = "Sample title",
    pros = listOf("First advantage","Second advantage"),
    cons = listOf("First disadvantage","Second disadvantage"),
    conclusion = "Sample conclusion"
)

val FIRST_SAMPLE_SMARTPHONE = LlmResponse(
    title = "First smartphone",
    pros = listOf("First advantage","Second advantage"),
    cons = listOf("First disadvantage","Second disadvantage"),
    conclusion = "Sample conclusion"
)

val SECOND_SAMPLE_SMARTPHONE = LlmResponse(
    title = "Second smartphone",
    pros = listOf("First advantage","Second advantage"),
    cons = listOf("First disadvantage","Second disadvantage"),
    conclusion = "Sample conclusion"
)

val SAMPLE_RESPONSE_LIST = ResponseList(
    listOf(FIRST_SAMPLE_SMARTPHONE,SECOND_SAMPLE_SMARTPHONE)
)
val EMPTY_RESPONSE = LlmResponse(
    title = "",
    pros = emptyList(),
    cons = emptyList(),
    conclusion = ""
)

