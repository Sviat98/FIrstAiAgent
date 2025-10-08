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

@Composable
fun TemperatureCombobox(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    temperatureOptions: List<Double>,
    currentTemperature: Double,
    onTemperatureChange: (Double) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }


    val temperatureState = TextFieldState(currentTemperature.toString())

    Box(
        modifier = Modifier.then(modifier)
    ) {
        // Поле ввода с заблокированным редактированием
        TextField(
            modifier = Modifier.width(128.dp),
            state = temperatureState,
            readOnly = true,
            trailingIcon = {
                IconButton(
                    onClick = {
                        expanded = true
                    },
                    enabled = enabled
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
            temperatureOptions.forEach { option ->
                DropdownMenuItem(
                    onClick = {
                        onTemperatureChange(option)
                        expanded = false
                    }
                ) {
                    Text(text = option.toString())
                }
            }
        }
    }
}