package com.everydayplus.app.features.expense.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ExpenseRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "expenses.json")

    private val gson = Gson()
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)

    fun getAll(): List<Expense> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<Expense>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(expenses: List<Expense>) {
        file.writeText(gson.toJson(expenses))
    }

    fun add(expense: Expense) {
        val expenses = getAll().toMutableList()
        expenses.add(0, expense)
        saveAll(expenses)
    }

    fun delete(id: String) {
        val expenses = getAll().toMutableList()
        expenses.removeAll { it.id == id }
        saveAll(expenses)
    }

    fun currentMonthExpenses(): List<Expense> {
        val currentMonth = monthFormat.format(Calendar.getInstance().time)
        return getAll().filter { monthFormat.format(java.util.Date(it.date)) == currentMonth }
    }

    fun categoryTotals(expenses: List<Expense>): Map<String, Double> {
        return expenses.filter { it.type == ExpenseType.EXPENSE }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }
}
