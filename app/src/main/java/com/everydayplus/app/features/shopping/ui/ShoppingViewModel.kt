package com.everydayplus.app.features.shopping.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.shopping.data.ShoppingItem
import com.everydayplus.app.features.shopping.data.ShoppingRepository
import kotlinx.coroutines.launch
import java.util.UUID

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShoppingRepository(application)

    var items by mutableStateOf<List<ShoppingItem>>(emptyList())
        private set

    init {
        loadItems()
    }

    private fun loadItems() {
        viewModelScope.launch {
            items = repository.getAll().sortedBy { it.isChecked }
        }
    }

    fun addItem(name: String, quantity: Int = 1, category: String = "General") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.add(ShoppingItem(id = UUID.randomUUID().toString(), name = name, quantity = quantity, category = category))
            loadItems()
        }
    }

    fun toggleChecked(item: ShoppingItem) {
        viewModelScope.launch {
            repository.toggleChecked(item.id)
            loadItems()
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.delete(item.id)
            loadItems()
        }
    }

    fun clearChecked() {
        viewModelScope.launch {
            repository.clearChecked()
            loadItems()
        }
    }
}
