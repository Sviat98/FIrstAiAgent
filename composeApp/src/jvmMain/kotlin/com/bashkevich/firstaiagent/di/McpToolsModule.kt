package com.bashkevich.firstaiagent.di

import com.bashkevich.firstaiagent.screens.mcp.McpToolsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val mcpToolsModule = module {
    viewModelOf(::McpToolsViewModel)
}