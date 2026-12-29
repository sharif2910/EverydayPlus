package com.everydayplus.app.features.reminders.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

enum class ReminderType { BIRTHDAY, ANNIVERSARY, CUSTOM }

data class Reminder(
    val id: String,
    val name: String,
    val type: ReminderType,
    val month: Int,
    val day: Int
)

class ReminderRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "reminders.json")

    private val gson = Gson()

    fun getAll(): List<Reminder> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Reminder>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(reminders: List<Reminder>) {
        file.writeText(gson.toJson(reminders))
    }

    fun add(reminder: Reminder) {
        val reminders = getAll().toMutableList()
        reminders.add(reminder)
        saveAll(reminders)
    }

    fun delete(id: String) {
        val reminders = getAll().toMutableList()
        reminders.removeAll { it.id == id }
        saveAll(reminders)
    }
}
