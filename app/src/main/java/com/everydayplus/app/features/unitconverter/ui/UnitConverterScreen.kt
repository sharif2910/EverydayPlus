package com.everydayplus.app.features.unitconverter.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val temperatureUnits = listOf("Celsius", "Fahrenheit", "Kelvin")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen() {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var inputText by remember { mutableStateOf("1") }
    var fromIndex by remember { mutableStateOf(0) }
    var toIndex by remember { mutableStateOf(1) }

    val options = if (category == UnitCategory.TEMPERATURE) null else unitsByCategory[category]
    val labels = options?.map { it.label } ?: temperatureUnits

    LaunchedEffect(category) {
        fromIndex = 0
        toIndex = if (labels.size > 1) 1 else 0
    }

    val result: String = remember(inputText, fromIndex, toIndex, category) {
        val value = inputText.toDoubleOrNull()
        if (value == null) "" else {
            val converted = if (category == UnitCategory.TEMPERATURE) {
                convertTemperature(value, temperatureUnits[fromIndex], temperatureUnits[toIndex])
            } else {
                convertLinear(value, options!![fromIndex], options[toIndex])
            }
            "%.4f".format(converted).trimEnd('0').trimEnd('.')
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Unit Converter", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UnitCategory.values().forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat },
                        label = { Text(cat.label) })
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedTextField(
                value = inputText, onValueChange = { inputText = it },
                label = { Text("Value") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            UnitDropdown(label = "From", options = labels, selectedIndex = fromIndex,
                onSelect = { fromIndex = it })
            Spacer(modifier = Modifier.height(12.dp))
            UnitDropdown(label = "To", options = labels, selectedIndex = toIndex,
                onSelect = { toIndex = it })
            Spacer(modifier = Modifier.height(24.dp))
            if (result.isNotEmpty()) {
                Text("Result: $result ${labels.getOrNull(toIndex) ?: ""}",
                    style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitDropdown(label: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = options.getOrElse(selectedIndex) { "" }, onValueChange = {}, readOnly = true,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { index, opt ->
                DropdownMenuItem(text = { Text(opt) }, onClick = { onSelect(index); expanded = false })
            }
        }
    }
}
