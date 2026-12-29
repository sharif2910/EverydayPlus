package com.everydayplus.app.features.water.data

import android.content.Context
import com.google.gson.Gson
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class WaterState(
    val dailyGoalMl: Int = 2000,
    val history: Map<String, Int> = emptyMap()
)

class WaterRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "water.json")

    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = dateFormat.format(Calendar.getInstance().time)

    fun getState(): WaterState {
        if (!file.exists()) return WaterState()
        return try {
            val json = file.readText()
            gson.fromJson(json, WaterState::class.java) ?: WaterState()
        } catch (e: Exception) {
            WaterState()
        }
    }

    private fun saveState(state: WaterState) {
        file.writeText(gson.toJson(state))
    }

    fun setGoal(goalMl: Int) {
        val state = getState()
        saveState(state.copy(dailyGoalMl = goalMl))
    }

    fun addIntake(ml: Int) {
        val state = getState()
        val today = todayKey()
        val current = state.history[today] ?: 0
        val newHistory = state.history + (today to (current + ml).coerceAtLeast(0))
        saveState(state.copy(history = newHistory))
    }

    fun todayIntake(): Int = getState().history[todayKey()] ?: 0
}
