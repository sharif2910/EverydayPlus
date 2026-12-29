package com.everydayplus.app.features.voicenotes.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.features.voicenotes.data.VoiceNote
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceNotesScreen(viewModel: VoiceNotesViewModel = viewModel()) {
    val context = LocalContext.current
    var hasAudioPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasAudioPermission = granted }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Voice Notes", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(
                        onClick = {
                            when {
                                !hasAudioPermission -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                viewModel.isRecording -> {
                                    val stamp = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date())
                                    viewModel.stopRecording("Voice note \u2014 $stamp")
                                }
                                else -> viewModel.startRecording(context)
                            }
                        },
                        modifier = Modifier.size(88.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (viewModel.isRecording) Color(0xFFD94A4A) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            if (viewModel.isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (viewModel.isRecording) "Stop recording" else "Start recording",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        when {
                            !hasAudioPermission -> "Tap to grant microphone permission"
                            viewModel.isRecording -> formatElapsed(viewModel.recordingElapsedMs)
                            else -> "Tap to record"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            if (viewModel.notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No voice notes yet", style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(viewModel.notes, key = { it.id }) { note ->
                        VoiceNoteRow(
                            note = note,
                            isPlaying = viewModel.currentlyPlayingId == note.id,
                            onPlayToggle = {
                                if (viewModel.currentlyPlayingId == note.id) viewModel.stopPlaying()
                                else viewModel.playNote(note)
                            },
                            onDelete = { viewModel.deleteNote(note) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceNoteRow(note: VoiceNote, isPlaying: Boolean, onPlayToggle: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPlayToggle) {
                Icon(
                    if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Stop playback" else "Play",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(note.label, style = MaterialTheme.typography.bodyLarge)
                Text(formatElapsed(note.durationMs), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete voice note",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatElapsed(millis: Long): String {
    val totalSeconds = millis / 1000
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%d:%02d".format(m, s)
}
