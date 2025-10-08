package com.bashkevich.firstaiagent.model

data class ChainOfThoughtsStrategy(
    val title: String,
    val prompt: String
)

val straightForwardStrategy = ChainOfThoughtsStrategy(
    title = "Ответ напрямую",
    prompt = "Дай ответ напрямую"
)

val stepByStepStrategy = ChainOfThoughtsStrategy(
    title = "Ответ пошагово",
    prompt = "Дай ответ пошагово"
)
