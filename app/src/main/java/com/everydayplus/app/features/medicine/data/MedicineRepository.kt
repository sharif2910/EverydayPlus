package com.everydayplus.app.features.medicine.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

class MedicineRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "medicines.json")

    private val gson = Gson()
    private val stampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    fun getAll(): List<Medicine> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Medicine>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(medicines: List<Medicine>) {
        file.writeText(gson.toJson(medicines))
    }

    fun add(medicine: Medicine) {
        val medicines = getAll().toMutableList()
        medicines.add(medicine)
        saveAll(medicines)
    }

    fun delete(id: String) {
        val medicines = getAll().toMutableList()
        medicines.removeAll { it.id == id }
        saveAll(medicines)
    }

    fun markDoseTaken(id: String) {
        val medicines = getAll().toMutableList()
        val index = medicines.indexOfFirst { it.id == id }
        if (index != -1) {
            val stamp = stampFormat.format(Date())
            medicines[index] = medicines[index].copy(doseHistory = medicines[index].doseHistory + stamp)
            saveAll(medicines)
        }
    }
}
