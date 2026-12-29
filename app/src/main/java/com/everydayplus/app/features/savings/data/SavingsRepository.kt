package com.everydayplus.app.features.savings.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class SavingsRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "savings_goals.json")

    private val gson = Gson()

    fun getAll(): List<SavingsGoal> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<SavingsGoal>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(goals: List<SavingsGoal>) {
        file.writeText(gson.toJson(goals))
    }

    fun add(goal: SavingsGoal) {
        val goals = getAll().toMutableList()
        goals.add(goal)
        saveAll(goals)
    }

    fun addContribution(id: String, amount: Double) {
        val goals = getAll().toMutableList()
        val index = goals.indexOfFirst { it.id == id }
        if (index != -1) {
            goals[index] = goals[index].copy(savedAmount = goals[index].savedAmount + amount)
            saveAll(goals)
        }
    }

    fun delete(id: String) {
        val goals = getAll().toMutableList()
        goals.removeAll { it.id == id }
        saveAll(goals)
    }
}
