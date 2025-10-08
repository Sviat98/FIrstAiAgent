package com.bashkevich.firstaiagent.components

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
import com.bashkevich.firstaiagent.model.ChainOfThoughtsStrategy
import kotlin.collections.forEach


@Composable
fun ChainOfThoughtsCombobox(
    modifier: Modifier = Modifier,
    chainOfThoughtsStrategyOptions: List<ChainOfThoughtsStrategy>,
    currentChainOfThoughtsStrategy: ChainOfThoughtsStrategy,
    onChainOfThoughtsStrategyChange: (ChainOfThoughtsStrategy) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val chainOfThoughtsStrategyState = TextFieldState(currentChainOfThoughtsStrategy.title)

    Box(
        modifier = Modifier.then(modifier)
    ) {
        // Поле ввода с заблокированным редактированием
        TextField(
            modifier = Modifier.width(256.dp),
            state = chainOfThoughtsStrategyState,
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
            chainOfThoughtsStrategyOptions.forEach { option ->
                DropdownMenuItem(
                    onClick = {
                        onChainOfThoughtsStrategyChange(option)
                        expanded = false
                    }
                ) {
                    Text(text = option.title)
                }
            }
        }
    }
}