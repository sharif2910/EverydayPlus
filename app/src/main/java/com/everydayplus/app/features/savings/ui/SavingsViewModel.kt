package com.everydayplus.app.features.savings.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.savings.data.SavingsGoal
import com.everydayplus.app.features.savings.data.SavingsRepository
import kotlinx.coroutines.launch
import java.util.UUID

class SavingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SavingsRepository(application)

    var goals by mutableStateOf<List<SavingsGoal>>(emptyList())
        private set

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            goals = repository.getAll()
        }
    }

    fun addGoal(name: String, target: Double) {
        if (name.isBlank() || target <= 0) return
        viewModelScope.launch {
            repository.add(SavingsGoal(id = UUID.randomUUID().toString(), name = name, targetAmount = target))
            load()
        }
    }

    fun contribute(goal: SavingsGoal, amount: Double) {
        if (amount <= 0) return
        viewModelScope.launch {
            repository.addContribution(goal.id, amount)
            load()
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.delete(goal.id)
            load()
        }
    }
}
