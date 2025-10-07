package com.bashkevich.firstaiagent.components

import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.llm.LLModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LlmModelCombobox(
    modifier: Modifier = Modifier,
    llmModelOptions: List<LLModel>,
    currentLlmModel: LLModel,
    onLlmModelChange: (LLModel) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val llmModelState = TextFieldState(currentLlmModel.mapToString())

    Box(
        modifier = Modifier.then(modifier)
    ) {
        // Поле ввода с заблокированным редактированием
        TextField(
            modifier = Modifier.width(256.dp),
            state = llmModelState,
            readOnly = true,
            trailingIcon = {
                IconButton(
                    onClick = {
                        expanded = true
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Open dropdown",
                    )
                }
            },
            colors = TextFieldDefaults.textFieldColors(
                disabledIndicatorColor = Color.Transparent,
                disabledTextColor = Color.Black,
                disabledLabelColor = Color.Gray,
                disabledTrailingIconColor = Color.Gray
            )
        )

        // Выпадающее меню
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            llmModelOptions.forEach { option ->
                DropdownMenuItem(
                    onClick = {
                        onLlmModelChange(option)
                        expanded = false
                    }
                ) {
                    Text(text = option.mapToString())
                }
            }
        }
    }
}

fun LLModel.mapToString() = when(this){
    OpenAIModels.CostOptimized.GPT4oMini -> "GPT-4o mini"
    OpenAIModels.CostOptimized.GPT4_1Nano -> "GPT-4.1 nano"
    OpenAIModels.CostOptimized.GPT4_1Mini -> "GPT-4.1 mini"
    OpenAIModels.Chat.GPT4o -> "GPT-4o"
    OpenAIModels.Chat.GPT4_1 ->  "GPT-4.1"
    OpenAIModels.Chat.GPT5 ->  "GPT-5"
    else->""
}