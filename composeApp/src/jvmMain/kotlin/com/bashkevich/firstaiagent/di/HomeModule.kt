package com.bashkevich.firstaiagent.di

import com.bashkevich.firstaiagent.screens.home.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    viewModelOf(::HomeViewModel)
}