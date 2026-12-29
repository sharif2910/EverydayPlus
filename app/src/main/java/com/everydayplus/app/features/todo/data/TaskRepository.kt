package com.everydayplus.app.features.todo.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class TaskRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "tasks.json")

    private val gson = Gson()

    fun getAll(): List<Task> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Task>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(tasks: List<Task>) {
        file.writeText(gson.toJson(tasks))
    }

    fun add(task: Task) {
        val tasks = getAll().toMutableList()
        tasks.add(0, task)
        saveAll(tasks)
    }

    fun update(task: Task) {
        val tasks = getAll().toMutableList()
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task
            saveAll(tasks)
        }
    }

    fun delete(id: String) {
        val tasks = getAll().toMutableList()
        tasks.removeAll { it.id == id }
        saveAll(tasks)
    }

    fun toggleDone(id: String) {
        val tasks = getAll().toMutableList()
        val index = tasks.indexOfFirst { it.id == id }
        if (index != -1) {
            tasks[index] = tasks[index].copy(isDone = !tasks[index].isDone)
            saveAll(tasks)
        }
    }
}
