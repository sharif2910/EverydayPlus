package com.everydayplus.app.features.habit.data

data class Habit(
    val id: String,
    val name: String,
    val completedDates: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
