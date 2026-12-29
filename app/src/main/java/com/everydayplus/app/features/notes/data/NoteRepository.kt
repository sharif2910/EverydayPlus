package com.everydayplus.app.features.notes.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class NoteRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "notes.json")

    private val gson = Gson()

    fun getAll(): List<Note> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Note>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(notes: List<Note>) {
        file.writeText(gson.toJson(notes))
    }

    fun add(note: Note) {
        val notes = getAll().toMutableList()
        notes.add(0, note)
        saveAll(notes)
    }

    fun update(note: Note) {
        val notes = getAll().toMutableList()
        val index = notes.indexOfFirst { it.id == note.id }
        if (index != -1) {
            notes[index] = note.copy(updatedAt = System.currentTimeMillis())
            saveAll(notes)
        }
    }

    fun delete(id: String) {
        val notes = getAll().toMutableList()
        notes.removeAll { it.id == id }
        saveAll(notes)
    }
}
