package com.everydayplus.app.features.water.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.water.data.WaterRepository
import kotlinx.coroutines.launch

class WaterViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WaterRepository(application)

    var goalMl by mutableStateOf(2000)
        private set
    var todayIntakeMl by mutableStateOf(0)
        private set

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val state = repository.getState()
            goalMl = state.dailyGoalMl
            todayIntakeMl = repository.todayIntake()
        }
    }

    fun addWater(ml: Int) {
        viewModelScope.launch {
            repository.addIntake(ml)
            load()
        }
    }

    fun setGoal(ml: Int) {
        if (ml <= 0) return
        viewModelScope.launch {
            repository.setGoal(ml)
            load()
        }
    }
}
