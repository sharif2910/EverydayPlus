package com.everydayplus.app.features.notes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.everydayplus.app.features.notes.data.Note
import com.everydayplus.app.features.notes.data.NoteRepository
import kotlinx.coroutines.launch
import java.util.UUID

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoteRepository(application)

    var notes by mutableStateOf<List<Note>>(emptyList())
        private set

    init {
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            notes = repository.getAll().sortedWith(
                compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt }
            )
        }
    }

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val note = Note(id = UUID.randomUUID().toString(), title = title, content = content)
            repository.add(note)
            loadNotes()
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            repository.update(note)
            loadNotes()
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repository.delete(id)
            loadNotes()
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.update(note.copy(isPinned = !note.isPinned))
            loadNotes()
        }
    }
}
