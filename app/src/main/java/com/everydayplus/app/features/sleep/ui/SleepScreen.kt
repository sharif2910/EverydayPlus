package com.everydayplus.app.features.sleep.ui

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
import com.everydayplus.app.features.sleep.data.SleepEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepScreen(viewModel: SleepViewModel = viewModel()) {
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sleep", style = MaterialTheme.typography.headlineMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "Log sleep")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (viewModel.entries.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Average sleep", style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("%.1f h".format(viewModel.averageHours()),
                                style = MaterialTheme.typography.headlineLarge)
                            Text("This is a general log, not medical advice.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (viewModel.entries.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
                        Text("No sleep logged yet", style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(viewModel.entries, key = { it.id }) { entry ->
                SleepRow(entry = entry, hours = viewModel.hoursFor(entry),
                    onDelete = { viewModel.deleteEntry(entry) })
            }
        }
    }

    if (showAddSheet) {
        AddSleepSheet(onDismiss = { showAddSheet = false }, onAdd = { bed, wake ->
            viewModel.addEntry(bed, wake)
            showAddSheet = false
        })
    }
}

@Composable
private fun SleepRow(entry: SleepEntry, hours: Double, onDelete: () -> Unit) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.date, style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("%.1f hours".format(hours), style = MaterialTheme.typography.titleLarge)
                Text("${timeFormat.format(Date(entry.bedTimeMillis))} \u2192 ${timeFormat.format(Date(entry.wakeTimeMillis))}",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSleepSheet(onDismiss: () -> Unit, onAdd: (Long, Long) -> Unit) {
    var bedHour by remember { mutableStateOf("23") }
    var bedMinute by remember { mutableStateOf("00") }
    var wakeHour by remember { mutableStateOf("07") }
    var wakeMinute by remember { mutableStateOf("00") }

    fun compute(): Pair<Long, Long>? {
        val bh = bedHour.toIntOrNull() ?: return null
        val bm = bedMinute.toIntOrNull() ?: return null
        val wh = wakeHour.toIntOrNull() ?: return null
        val wm = wakeMinute.toIntOrNull() ?: return null
        if (bh !in 0..23 || wh !in 0..23 || bm !in 0..59 || wm !in 0..59) return null
        val wake = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, wh); set(Calendar.MINUTE, wm); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val bed = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, bh); set(Calendar.MINUTE, bm); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (!bed.before(wake)) bed.add(Calendar.DAY_OF_YEAR, -1)
        return bed.timeInMillis to wake.timeInMillis
    }

    val computed = compute()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("Log Sleep (24-hour time)", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Went to bed", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = bedHour, onValueChange = { bedHour = it.take(2) },
                    label = { Text("Hour") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = bedMinute, onValueChange = { bedMinute = it.take(2) },
                    label = { Text("Min") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Woke up", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = wakeHour, onValueChange = { wakeHour = it.take(2) },
                    label = { Text("Hour") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = wakeMinute, onValueChange = { wakeMinute = it.take(2) },
                    label = { Text("Min") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { computed?.let { onAdd(it.first, it.second) } },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = computed != null
            ) { Text("Save") }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
