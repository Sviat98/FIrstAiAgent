package com.bashkevich.firstaiagent.home

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import com.bashkevich.firstaiagent.model.ChatMessage

import com.bashkevich.firstaiagent.mvi.UiAction
import com.bashkevich.firstaiagent.mvi.UiEvent
import com.bashkevich.firstaiagent.mvi.UiState

@Immutable
sealed class HomeUiEvent : UiEvent {
    class SendToLlm(val input: String): HomeUiEvent()
    class SelectTemperature(val temperature: Double): HomeUiEvent()
    object ClearHistory: HomeUiEvent()
}

@Immutable
data class HomeState(
    val input: TextFieldState,
    val temperature: Double,
    val isResponseLoading: Boolean,
    val messages: List<ChatMessage>
) : UiState {
    companion object {
        fun initial() = HomeState(
            input = TextFieldState(""),
            temperature = 0.0,
            isResponseLoading = false,
            messages = emptyList()
        )
    }
}

@Immutable
sealed class HomeAction : UiAction {

}