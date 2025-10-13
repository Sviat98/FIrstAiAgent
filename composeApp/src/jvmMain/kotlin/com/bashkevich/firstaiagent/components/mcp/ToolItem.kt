package com.bashkevich.firstaiagent.components.mcp

import ai.koog.agents.core.tools.Tool
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun McpToolItem(
    modifier: Modifier = Modifier,
    tool: Tool<*,*>
){
    val toolDescriptor = tool.descriptor
    Column(
        modifier = Modifier.then(modifier),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = toolDescriptor.name, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold)
        Text(toolDescriptor.description)
        val requiredParameters = toolDescriptor.requiredParameters
        if (requiredParameters.isNotEmpty()){
            Text("Обязательные параметры:")
            requiredParameters.forEach { param->
                Text("${param.name}: ${param.type.name} - ${param.description}")
            }
        }
        val optionalParameters = toolDescriptor.optionalParameters
        if (optionalParameters.isNotEmpty()){
            Text("Обязательные параметры:")
            optionalParameters.forEach { param->
                Text("${param.name}: ${param.type.name} - ${param.description}")
            }
        }
    }
}