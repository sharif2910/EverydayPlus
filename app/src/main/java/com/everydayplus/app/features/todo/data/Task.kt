package com.everydayplus.app.features.todo.data

enum class Priority { LOW, MEDIUM, HIGH }

data class Task(
    val id: String,
    val title: String,
    val isDone: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null,
    val category: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
