package com.everydayplus.app.features.timer.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TimerViewModel : ViewModel() {

    var totalSeconds by mutableStateOf(60)
        private set
    var remainingSeconds by mutableStateOf(60)
        private set
    var isRunning by mutableStateOf(false)
        private set
    var isFinished by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun setDuration(seconds: Int) {
        if (isRunning) return
        totalSeconds = seconds
        remainingSeconds = seconds
        isFinished = false
    }

    fun start() {
        if (remainingSeconds <= 0) return
        isRunning = true
        isFinished = false
        job = viewModelScope.launch {
            while (remainingSeconds > 0) {
                delay(1000)
                remainingSeconds--
            }
            isRunning = false
            isFinished = true
        }
    }

    fun pause() {
        job?.cancel()
        isRunning = false
    }

    fun reset() {
        job?.cancel()
        isRunning = false
        isFinished = false
        remainingSeconds = totalSeconds
    }

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
    }
}
