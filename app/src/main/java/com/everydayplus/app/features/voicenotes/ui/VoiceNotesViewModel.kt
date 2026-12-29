package com.everydayplus.app.features.voicenotes.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.voicenotes.data.VoiceNote
import com.everydayplus.app.features.voicenotes.data.VoiceNoteRepository
import com.everydayplus.app.features.voicenotes.data.VoicePlayer
import com.everydayplus.app.features.voicenotes.data.VoiceRecorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class VoiceNotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VoiceNoteRepository(application)
    private val recorder = VoiceRecorder()
    private val player = VoicePlayer()
    private var currentOutputFile: File? = null
    private var tickerJob: Job? = null

    var notes by mutableStateOf<List<VoiceNote>>(emptyList())
        private set
    var isRecording by mutableStateOf(false)
        private set
    var recordingElapsedMs by mutableStateOf(0L)
        private set
    var currentlyPlayingId by mutableStateOf<String?>(null)
        private set

    init {
        load()
    }

    private fun load() {
        notes = repository.getAll()
    }

    fun startRecording(context: Context) {
        val file = repository.newAudioFile()
        if (recorder.start(context, file)) {
            currentOutputFile = file
            isRecording = true
            recordingElapsedMs = 0L
            tickerJob = viewModelScope.launch {
                while (isRecording) {
                    delay(1000)
                    recordingElapsedMs += 1000
                }
            }
        }
    }

    fun stopRecording(label: String) {
        val duration = recorder.stop()
        tickerJob?.cancel()
        isRecording = false
        val file = currentOutputFile
        if (file != null && file.exists() && file.length() > 0) {
            repository.add(
                VoiceNote(
                    id = UUID.randomUUID().toString(),
                    label = label.ifBlank { "Voice note" },
                    fileName = file.name,
                    durationMs = duration
                )
            )
            load()
        }
        currentOutputFile = null
    }

    fun cancelRecording() {
        recorder.cancel()
        tickerJob?.cancel()
        isRecording = false
        currentOutputFile?.delete()
        currentOutputFile = null
    }

    fun playNote(note: VoiceNote) {
        val file = repository.audioFileFor(note)
        currentlyPlayingId = note.id
        player.play(file.absolutePath) { currentlyPlayingId = null }
    }

    fun stopPlaying() {
        player.stop()
        currentlyPlayingId = null
    }

    fun deleteNote(note: VoiceNote) {
        if (currentlyPlayingId == note.id) stopPlaying()
        repository.delete(note.id)
        load()
    }

    override fun onCleared() {
        super.onCleared()
        recorder.cancel()
        player.stop()
    }
}
