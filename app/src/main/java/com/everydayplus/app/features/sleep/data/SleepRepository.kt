package com.everydayplus.app.features.sleep.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class SleepEntry(
    val id: String,
    val bedTimeMillis: Long,
    val wakeTimeMillis: Long,
    val date: String
)

class SleepRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "sleep.json")

    private val gson = Gson()

    fun getAll(): List<SleepEntry> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<SleepEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(entries: List<SleepEntry>) {
        file.writeText(gson.toJson(entries))
    }

    fun add(entry: SleepEntry) {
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
