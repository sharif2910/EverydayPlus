package com.everydayplus.app.features.shopping.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class ShoppingRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "shopping.json")

    private val gson = Gson()

    fun getAll(): List<ShoppingItem> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<ShoppingItem>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(items: List<ShoppingItem>) {
        file.writeText(gson.toJson(items))
    }

    fun add(item: ShoppingItem) {
        val items = getAll().toMutableList()
        items.add(item)
        saveAll(items)
    }

    fun toggleChecked(id: String) {
        val items = getAll().toMutableList()
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) {
            items[index] = items[index].copy(isChecked = !items[index].isChecked)
            saveAll(items)
        }
    }

    fun delete(id: String) {
        val items = getAll().toMutableList()
        items.removeAll { it.id == id }
        saveAll(items)
    }

    fun clearChecked() {
        val items = getAll().toMutableList()
        items.removeAll { it.isChecked }
        saveAll(items)
    }
}
