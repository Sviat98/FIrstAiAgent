package com.bashkevich.firstaiagent.di

import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import org.koin.dsl.module

val appModule = module {
    single<OpenAILLMClient> {
        val openAiApiKey = System.getenv("OPENAI_API_KEY")
        val openAIClient = OpenAILLMClient(openAiApiKey)
        openAIClient
    }
}