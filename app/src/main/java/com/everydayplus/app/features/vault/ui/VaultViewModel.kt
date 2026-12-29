package com.everydayplus.app.features.vault.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.vault.data.VaultEntry
import com.everydayplus.app.features.vault.data.VaultRepository
import kotlinx.coroutines.launch
import java.util.UUID

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VaultRepository(application)

    var entries by mutableStateOf<List<VaultEntry>>(emptyList())
        private set

    fun load() {
        viewModelScope.launch {
            entries = repository.getAll()
        }
    }

    fun addEntry(title: String, username: String, password: String, notes: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.add(VaultEntry(id = UUID.randomUUID().toString(), title = title, username = username, password = password, notes = notes))
            load()
        }
    }

    fun deleteEntry(entry: VaultEntry) {
        viewModelScope.launch {
            repository.delete(entry.id)
            load()
        }
    }
}
