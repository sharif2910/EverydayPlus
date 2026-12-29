package com.everydayplus.app.features.reminders.ui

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
import com.everydayplus.app.features.reminders.data.Reminder
import com.everydayplus.app.features.reminders.data.ReminderType

private val monthNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(viewModel: ReminderViewModel = viewModel()) {
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Reminders", style = MaterialTheme.typography.headlineMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "Add reminder")
            }
        }
    ) { padding ->
        if (viewModel.reminders.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No reminders yet", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.reminders, key = { it.id }) { reminder ->
                    ReminderRow(
                        reminder = reminder,
                        daysUntil = viewModel.daysUntilNext(reminder),
                        onDelete = { viewModel.deleteReminder(reminder) }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddReminderSheet(onDismiss = { showAddSheet = false }, onAdd = { name, type, month, day ->
            viewModel.addReminder(name, type, month, day)
            showAddSheet = false
        })
    }
}

@Composable
private fun ReminderRow(reminder: Reminder, daysUntil: Int, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(reminder.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${reminder.type.name.lowercase().replaceFirstChar { it.uppercase() }} \u2022 " +
                        "${monthNames.getOrElse(reminder.month - 1) { "?" }} ${reminder.day}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (daysUntil == 0) "Today" else "In $daysUntil days",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete reminder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReminderSheet(onDismiss: () -> Unit, onAdd: (String, ReminderType, Int, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ReminderType.BIRTHDAY) }
    var monthText by remember { mutableStateOf("") }
    var dayText by remember { mutableStateOf("") }

    val month = monthText.toIntOrNull()
    val day = dayText.toIntOrNull()
    val valid = name.isNotBlank() && month != null && month in 1..12 && day != null && day in 1..31

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("New Reminder", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReminderType.values().forEach { t ->
                    FilterChip(
                        selected = type == t, onClick = { type = t },
                        label = { Text(t.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = monthText, onValueChange = { monthText = it.take(2) },
                    label = { Text("Month (1-12)") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = dayText, onValueChange = { dayText = it.take(2) },
                    label = { Text("Day (1-31)") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { onAdd(name, type, month!!, day!!) },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = valid
            ) { Text("Save") }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
