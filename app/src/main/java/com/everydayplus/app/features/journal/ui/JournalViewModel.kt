package com.everydayplus.app.features.journal.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.journal.data.JournalEntry
import com.everydayplus.app.features.journal.data.JournalRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JournalRepository(application)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    var entries by mutableStateOf<List<JournalEntry>>(emptyList())
        private set

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            entries = repository.getAll()
        }
    }

    fun addEntry(text: String, mood: String, photoPath: String?) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.add(
                JournalEntry(
                    id = UUID.randomUUID().toString(), text = text, mood = mood,
                    photoPath = photoPath, date = dateFormat.format(java.util.Date())
                )
            )
            load()
        }
    }

    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch {
            repository.delete(entry.id)
            load()
        }
    }
}
