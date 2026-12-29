package com.everydayplus.app.features.savings.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.features.savings.data.SavingsGoal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(viewModel: SavingsViewModel = viewModel()) {
    var showAddSheet by remember { mutableStateOf(false) }
    var contributingTo by remember { mutableStateOf<SavingsGoal?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Savings Goals", style = MaterialTheme.typography.headlineMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "Add goal")
            }
        }
    ) { padding ->
        if (viewModel.goals.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No savings goals yet", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.goals, key = { it.id }) { goal ->
                    GoalCard(goal = goal, onContribute = { contributingTo = goal },
                        onDelete = { viewModel.deleteGoal(goal) })
                }
            }
        }
    }

    if (showAddSheet) {
        AddGoalSheet(onDismiss = { showAddSheet = false }, onAdd = { name, target ->
            viewModel.addGoal(name, target)
            showAddSheet = false
        })
    }
    contributingTo?.let { goal ->
        ContributeSheet(goal = goal, onDismiss = { contributingTo = null }, onContribute = { amount ->
            viewModel.contribute(goal, amount)
            contributingTo = null
        })
    }
}

@Composable
private fun GoalCard(goal: SavingsGoal, onContribute: () -> Unit, onDelete: () -> Unit) {
    val progress = (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(goal.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete goal",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round)
            Spacer(modifier = Modifier.height(8.dp))
            Text("$${"%.2f".format(goal.savedAmount)} of $${"%.2f".format(goal.targetAmount)}",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onContribute, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                Text("Add Contribution")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalSheet(onDismiss: () -> Unit, onAdd: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("New Savings Goal", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Goal name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = targetText, onValueChange = { targetText = it },
                label = { Text("Target amount") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { targetText.toDoubleOrNull()?.let { onAdd(name, it) } },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = name.isNotBlank() && targetText.toDoubleOrNull() != null
            ) { Text("Create Goal") }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContributeSheet(goal: SavingsGoal, onDismiss: () -> Unit, onContribute: (Double) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("Add to ${goal.name}", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = amountText, onValueChange = { amountText = it },
                label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { amountText.toDoubleOrNull()?.let { onContribute(it) } },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = amountText.toDoubleOrNull() != null
            ) { Text("Add") }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
