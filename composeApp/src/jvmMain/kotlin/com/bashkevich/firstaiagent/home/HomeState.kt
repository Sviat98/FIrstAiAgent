package com.bashkevich.firstaiagent.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable

import com.bashkevich.firstaiagent.mvi.UiAction
import com.bashkevich.firstaiagent.mvi.UiEvent
import com.bashkevich.firstaiagent.mvi.UiState

@Immutable
sealed class HomeUiEvent : UiEvent {
    class SendToLlm(val input: String): HomeUiEvent()
}

@Immutable
data class HomeState(
    val input: TextFieldState,
    val question: String,
    val isResponseLoading: Boolean,
    val response: String
) : UiState {
    companion object {
        fun initial() = HomeState(
            input = TextFieldState(""),
            question = "",
            isResponseLoading = false,
            response = ""
        )
    }
}

@Immutable
sealed class HomeAction : UiAction {

}