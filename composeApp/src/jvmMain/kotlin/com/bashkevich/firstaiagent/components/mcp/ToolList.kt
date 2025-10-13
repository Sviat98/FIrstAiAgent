package com.bashkevich.firstaiagent.components.mcp

import ai.koog.agents.core.tools.Tool
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun McpToolList(
    modifier: Modifier = Modifier,
    tools: List<Tool<*, *>>
){
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tools.forEach { tool ->
            McpToolItem(
                modifier = Modifier.background(Color.LightGray).padding(8.dp),
                tool = tool
            )
        }
    }

}