package com.everydayplus.app.features.habit.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HabitRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "habits.json")

    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = dateFormat.format(Calendar.getInstance().time)

    fun getAll(): List<Habit> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(habits: List<Habit>) {
        file.writeText(gson.toJson(habits))
    }

    fun add(habit: Habit) {
        val habits = getAll().toMutableList()
        habits.add(habit)
        saveAll(habits)
    }

    fun toggleToday(id: String) {
        val today = todayKey()
        val habits = getAll().toMutableList()
        val index = habits.indexOfFirst { it.id == id }
        if (index != -1) {
            val habit = habits[index]
            val newDates = if (habit.completedDates.contains(today)) {
                habit.completedDates - today
            } else {
                habit.completedDates + today
            }
            habits[index] = habit.copy(completedDates = newDates)
            saveAll(habits)
        }
    }

    fun delete(id: String) {
        val habits = getAll().toMutableList()
        habits.removeAll { it.id == id }
        saveAll(habits)
    }

    fun currentStreak(habit: Habit): Int {
        var streak = 0
        val cal = Calendar.getInstance()
        while (true) {
            val key = dateFormat.format(cal.time)
            if (habit.completedDates.contains(key)) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else break
        }
        return streak
    }
}
