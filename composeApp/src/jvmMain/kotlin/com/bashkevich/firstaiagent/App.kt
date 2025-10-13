package com.bashkevich.firstaiagent

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.bashkevich.firstaiagent.di.appModule
import com.bashkevich.firstaiagent.di.homeModule
import com.bashkevich.firstaiagent.di.mcpToolsModule
import com.bashkevich.firstaiagent.screens.mcp.McpToolsScreen
import com.bashkevich.firstaiagent.screens.mcp.McpToolsViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

import org.koin.compose.KoinMultiplatformApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.KoinConfiguration

@OptIn(KoinExperimentalAPI::class)
@Composable
@Preview
fun App() {
    KoinMultiplatformApplication(config = KoinConfiguration{
       modules(appModule,homeModule, mcpToolsModule)
    }){
        MaterialTheme {
//            val homeViewModel = koinViewModel<HomeViewModel>()
//            HomeScreen(
//                viewModel = homeViewModel
//            )
            val mcpToolsViewModel = koinViewModel<McpToolsViewModel>()
            McpToolsScreen(
                viewModel = mcpToolsViewModel
            )
        }
    }

}