package com.bashkevich.firstaiagent.di

import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.llms.all.simpleOpenAIExecutor
import ai.koog.prompt.executor.model.PromptExecutor
import org.koin.dsl.module

val appModule = module {
    single<OpenAILLMClient> {
        val openAiApiKey = System.getenv("OPENAI_API_KEY")
        val openAIClient = OpenAILLMClient(openAiApiKey)
        openAIClient
    }

    single<PromptExecutor> {
        val openAiApiKey = System.getenv("OPENAI_API_KEY")
        simpleOpenAIExecutor(openAiApiKey)
    }
}