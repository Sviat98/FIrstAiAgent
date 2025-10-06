package com.bashkevich.firstaiagent

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.bashkevich.firstaiagent.di.appModule
import com.bashkevich.firstaiagent.di.homeModule
import com.bashkevich.firstaiagent.home.HomeScreen
import com.bashkevich.firstaiagent.home.HomeViewModel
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
       modules(appModule,homeModule)
    }){
        MaterialTheme {
            val homeViewModel = koinViewModel<HomeViewModel>()
            HomeScreen(
                viewModel = homeViewModel
            )
        }
    }

}