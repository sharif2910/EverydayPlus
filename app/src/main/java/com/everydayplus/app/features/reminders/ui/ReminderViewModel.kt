package com.everydayplus.app.features.reminders.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.reminders.data.Reminder
import com.everydayplus.app.features.reminders.data.ReminderRepository
import com.everydayplus.app.features.reminders.data.ReminderType
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReminderRepository(application)

    var reminders by mutableStateOf<List<Reminder>>(emptyList())
        private set

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            reminders = repository.getAll().sortedBy { daysUntilNext(it) }
        }
    }

    fun addReminder(name: String, type: ReminderType, month: Int, day: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.add(Reminder(id = UUID.randomUUID().toString(), name = name, type = type, month = month, day = day))
            load()
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.delete(reminder.id)
            load()
        }
    }

    fun daysUntilNext(reminder: Reminder): Int {
        val today = Calendar.getInstance()
        val target = Calendar.getInstance()
        target.set(Calendar.MONTH, reminder.month - 1)
        target.set(Calendar.DAY_OF_MONTH, reminder.day)
        target.set(Calendar.HOUR_OF_DAY, 0)
        target.set(Calendar.MINUTE, 0)
        target.set(Calendar.SECOND, 0)
        if (target.before(today)) {
            target.add(Calendar.YEAR, 1)
        }
        val diffMillis = target.timeInMillis - today.timeInMillis
        return (diffMillis / (1000 * 60 * 60 * 24)).toInt()
    }
}
