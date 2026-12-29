package com.everydayplus.app.features.habit.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.habit.data.Habit
import com.everydayplus.app.features.habit.data.HabitRepository
import kotlinx.coroutines.launch
import java.util.UUID

class HabitsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HabitRepository(application)

    var habits by mutableStateOf<List<Habit>>(emptyList())
        private set

    init {
        loadHabits()
    }

    private fun loadHabits() {
        viewModelScope.launch {
            habits = repository.getAll()
        }
    }

    fun addHabit(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.add(Habit(id = UUID.randomUUID().toString(), name = name))
            loadHabits()
        }
    }

    fun toggleToday(habit: Habit) {
        viewModelScope.launch {
            repository.toggleToday(habit.id)
            loadHabits()
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.delete(habit.id)
            loadHabits()
        }
    }

    fun isDoneToday(habit: Habit): Boolean =
        habit.completedDates.contains(repository.todayKey())

    fun streakFor(habit: Habit): Int = repository.currentStreak(habit)
}
