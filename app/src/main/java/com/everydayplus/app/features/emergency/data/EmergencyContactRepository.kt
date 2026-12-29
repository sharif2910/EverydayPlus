package com.everydayplus.app.features.emergency.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class EmergencyContact(
    val id: String,
    val name: String,
    val relation: String = "",
    val phone: String
)

class EmergencyContactRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "emergency_contacts.json")

    private val gson = Gson()

    fun getAll(): List<EmergencyContact> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<EmergencyContact>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(contacts: List<EmergencyContact>) {
        file.writeText(gson.toJson(contacts))
    }

    fun add(contact: EmergencyContact) {
        val contacts = getAll().toMutableList()
        contacts.add(contact)
        saveAll(contacts)
    }

    fun delete(id: String) {
        val contacts = getAll().toMutableList()
        contacts.removeAll { it.id == id }
        saveAll(contacts)
    }
}
