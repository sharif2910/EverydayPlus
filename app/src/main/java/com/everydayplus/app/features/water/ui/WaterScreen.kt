package com.everydayplus.app.features.water.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val quickAmounts = listOf(100, 250, 500)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterScreen(viewModel: WaterViewModel = viewModel()) {
    var showGoalDialog by remember { mutableStateOf(false) }
    val progress = (viewModel.todayIntakeMl.toFloat() / viewModel.goalMl.toFloat()).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Water", style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    TextButton(onClick = { showGoalDialog = true }) { Text("Set Goal") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WaterWaveIndicator(progress = progress, modifier = Modifier.size(200.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("${viewModel.todayIntakeMl} / ${viewModel.goalMl} ml", style = MaterialTheme.typography.titleLarge)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 20.dp)) {
                quickAmounts.forEach { amount ->
                    Button(onClick = { viewModel.addWater(amount) }, shape = MaterialTheme.shapes.medium) {
                        Text("+${amount}ml")
                    }
                }
            }
        }
    }

    if (showGoalDialog) {
        GoalDialog(currentGoal = viewModel.goalMl, onDismiss = { showGoalDialog = false },
            onConfirm = { viewModel.setGoal(it); showGoalDialog = false })
    }
}

@Composable
private fun GoalDialog(currentGoal: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var text by remember { mutableStateOf(currentGoal.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Goal (ml)") },
        text = {
            OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth())
        },
        confirmButton = {
            TextButton(onClick = { text.toIntOrNull()?.let { onConfirm(it) } }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
