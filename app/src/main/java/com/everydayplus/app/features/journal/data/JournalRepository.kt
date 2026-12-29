package com.everydayplus.app.features.journal.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class JournalEntry(
    val id: String,
    val text: String,
    val mood: String = "Neutral",
    val photoPath: String? = null,
    val date: String,
    val createdAt: Long = System.currentTimeMillis()
)

class JournalRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "journal.json")

    private val gson = Gson()

    fun getAll(): List<JournalEntry> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<JournalEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(entries: List<JournalEntry>) {
        file.writeText(gson.toJson(entries))
    }

    fun add(entry: JournalEntry) {
        val entries = getAll().toMutableList()
        entries.add(0, entry)
        saveAll(entries)
    }

    fun delete(id: String) {
        val entries = getAll().toMutableList()
        entries.removeAll { it.id == id }
        saveAll(entries)
    }
}
