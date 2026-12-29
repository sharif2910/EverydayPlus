package com.everydayplus.app.features.sleep.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.sleep.data.SleepEntry
import com.everydayplus.app.features.sleep.data.SleepRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SleepViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SleepRepository(application)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    var entries by mutableStateOf<List<SleepEntry>>(emptyList())
        private set

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            entries = repository.getAll()
        }
    }

    fun addEntry(bedTimeMillis: Long, wakeTimeMillis: Long) {
        if (wakeTimeMillis <= bedTimeMillis) return
        viewModelScope.launch {
            repository.add(
                SleepEntry(
                    id = UUID.randomUUID().toString(),
                    bedTimeMillis = bedTimeMillis,
                    wakeTimeMillis = wakeTimeMillis,
                    date = dateFormat.format(Date(wakeTimeMillis))
                )
            )
            load()
        }
    }

    fun deleteEntry(entry: SleepEntry) {
        viewModelScope.launch {
            repository.delete(entry.id)
            load()
        }
    }

    fun hoursFor(entry: SleepEntry): Double =
        (entry.wakeTimeMillis - entry.bedTimeMillis) / 3_600_000.0

    fun averageHours(): Double =
        if (entries.isEmpty()) 0.0 else entries.map { hoursFor(it) }.average()
}
