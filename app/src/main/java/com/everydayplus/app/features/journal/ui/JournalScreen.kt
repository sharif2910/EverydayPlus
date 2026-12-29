package com.everydayplus.app.features.journal.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.everydayplus.app.features.journal.data.JournalEntry
import java.io.File

private val moods = listOf("Happy", "Neutral", "Sad", "Excited", "Anxious")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(viewModel: JournalViewModel = viewModel()) {
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Journal", style = MaterialTheme.typography.headlineMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "New entry")
            }
        }
    ) { padding ->
        if (viewModel.entries.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No journal entries yet", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.entries, key = { it.id }) { entry ->
                    JournalRow(entry = entry, onDelete = { viewModel.deleteEntry(entry) })
                }
            }
        }
    }

    if (showAddSheet) {
        AddJournalSheet(onDismiss = { showAddSheet = false }, onAdd = { text, mood, photo ->
            viewModel.addEntry(text, mood, photo)
            showAddSheet = false
        })
    }
}

@Composable
private fun JournalRow(entry: JournalEntry, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.date, style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(entry.mood, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete entry",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(entry.text, style = MaterialTheme.typography.bodyLarge)
            if (!entry.photoPath.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                AsyncImage(
                    model = Uri.parse(entry.photoPath),
                    contentDescription = "Journal photo",
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddJournalSheet(onDismiss: () -> Unit, onAdd: (String, String, String?) -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("Neutral") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (!success) photoUri = null
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("New Journal Entry", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                moods.forEach { m ->
                    FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                label = { Text("What's on your mind?") },
                modifier = Modifier.fillMaxWidth(), minLines = 4
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    val dir = File(context.filesDir, "journal_photos").apply { mkdirs() }
                    val file = File(dir, "journal_${System.currentTimeMillis()}.jpg")
                    val uri = FileProvider.getUriForFile(context, "com.everydayplus.app.fileprovider", file)
                    photoUri = uri
                    cameraLauncher.launch(uri)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (photoUri == null) "Attach Photo" else "Photo Attached")
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { onAdd(text, mood, photoUri?.toString()) },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = text.isNotBlank()
            ) { Text("Save Entry") }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
