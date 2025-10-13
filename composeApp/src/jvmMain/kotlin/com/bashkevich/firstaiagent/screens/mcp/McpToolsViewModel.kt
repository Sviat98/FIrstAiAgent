package com.bashkevich.firstaiagent.screens.mcp

import ai.koog.agents.mcp.McpToolRegistryProvider
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.Flow

import com.bashkevich.firstaiagent.mvi.BaseViewModel
import kotlinx.coroutines.launch

class McpToolsViewModel : BaseViewModel<McpToolsState, McpToolsUiEvent, McpToolsAction>() {

    private val _state = MutableStateFlow(McpToolsState.initial())
    override val state: StateFlow<McpToolsState>
        get() = _state.asStateFlow()

    val actions: Flow<McpToolsAction>
        get() = super.action

    fun onEvent(uiEvent: McpToolsUiEvent) {
        // some feature-specific logic
        when (uiEvent) {
            is McpToolsUiEvent.GetTools -> {
                getMcpServerTools(uiEvent.mcpUrl)
            }

            is McpToolsUiEvent.Clear -> {
                clearWindow()
            }
        }
    }

    private fun getMcpServerTools(mcpUrl: String){
        viewModelScope.launch {
            reduceState { oldState -> oldState.copy(tools = emptyList(), isLoading = true) }

            val toolRegistry = McpToolRegistryProvider.fromTransport(
                transport = McpToolRegistryProvider.defaultSseTransport(mcpUrl)
            )

            reduceState { oldState -> oldState.copy(tools = toolRegistry.tools, isLoading = false) }
        }

    }

    private fun clearWindow() {
        reduceState { oldState -> oldState.copy(tools = emptyList(), mcpUrl = TextFieldState("")) }
    }

    private fun reduceState(reducer: (McpToolsState) -> McpToolsState) {
        _state.update(reducer)
    }

}