package com.bashkevich.firstaiagent.screens.mcp

import ai.koog.agents.core.tools.Tool
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable

import com.bashkevich.firstaiagent.mvi.UiAction
import com.bashkevich.firstaiagent.mvi.UiEvent
import com.bashkevich.firstaiagent.mvi.UiState

@Immutable
sealed class McpToolsUiEvent : UiEvent {
    class GetTools(val mcpUrl: String) : McpToolsUiEvent()
    object Clear: McpToolsUiEvent()

}

@Immutable
data class McpToolsState(
    val isLoading: Boolean,
    val mcpUrl: TextFieldState,
    val tools: List<Tool<*, *>>
) : UiState {
    companion object {
        fun initial() = McpToolsState(
            isLoading = false,
            mcpUrl = TextFieldState(""),
            tools = emptyList()
        )
    }
}

@Immutable
sealed class McpToolsAction : UiAction {

}