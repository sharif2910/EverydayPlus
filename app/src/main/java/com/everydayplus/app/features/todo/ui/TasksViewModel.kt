package com.everydayplus.app.features.todo.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.todo.data.Priority
import com.everydayplus.app.features.todo.data.Task
import com.everydayplus.app.features.todo.data.TaskRepository
import kotlinx.coroutines.launch
import java.util.UUID

class TasksViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application)

    var tasks by mutableStateOf<List<Task>>(emptyList())
        private set

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            tasks = repository.getAll().sortedWith(
                compareBy({ it.isDone }, { -it.priority.ordinal })
            )
        }
    }

    fun addTask(title: String, priority: Priority = Priority.MEDIUM, category: String? = null) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.add(Task(id = UUID.randomUUID().toString(), title = title, priority = priority, category = category))
            loadTasks()
        }
    }

    fun toggleDone(task: Task) {
        viewModelScope.launch {
            repository.toggleDone(task.id)
            loadTasks()
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task.id)
            loadTasks()
        }
    }
}
