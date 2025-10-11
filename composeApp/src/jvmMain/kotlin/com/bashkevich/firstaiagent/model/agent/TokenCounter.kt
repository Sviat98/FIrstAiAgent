package com.bashkevich.firstaiagent.model.agent

fun Int.tokensForRussianSymbols() = (this*0.4).toInt()

fun Int.tokensForEnglishSymbols() = (this*0.25).toInt()