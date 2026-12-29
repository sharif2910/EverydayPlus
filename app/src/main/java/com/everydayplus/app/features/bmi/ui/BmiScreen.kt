package com.everydayplus.app.features.bmi.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiScreen() {
    var heightCm by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf("") }

    val h = heightCm.toDoubleOrNull()
    val w = weightKg.toDoubleOrNull()
    val bmi = if (h != null && w != null && h > 0) w / ((h / 100) * (h / 100)) else null

    val category = bmi?.let {
        when {
            it < 18.5 -> "Underweight"
            it < 25 -> "Normal"
            it < 30 -> "Overweight"
            else -> "Obese"
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("BMI Calculator", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = heightCm, onValueChange = { heightCm = it },
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = weightKg, onValueChange = { weightKg = it },
                label = { Text("Weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))
            if (bmi != null && category != null) {
                Text("%.1f".format(bmi), style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(category, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "This is a general reference, not a medical diagnosis. Talk to a doctor for personalized advice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
