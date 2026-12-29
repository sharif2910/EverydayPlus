package com.everydayplus.app.features.expense.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.expense.data.Expense
import com.everydayplus.app.features.expense.data.ExpenseRepository
import com.everydayplus.app.features.expense.data.ExpenseType
import kotlinx.coroutines.launch
import java.util.UUID

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExpenseRepository(application)

    var expenses by mutableStateOf<List<Expense>>(emptyList())
        private set
    var categoryTotals by mutableStateOf<Map<String, Double>>(emptyMap())
        private set

    val monthlyIncome: Double get() = expenses.filter { it.type == ExpenseType.INCOME }.sumOf { it.amount }
    val monthlyExpense: Double get() = expenses.filter { it.type == ExpenseType.EXPENSE }.sumOf { it.amount }
    val balance: Double get() = monthlyIncome - monthlyExpense

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            expenses = repository.currentMonthExpenses()
            categoryTotals = repository.categoryTotals(expenses)
        }
    }

    fun addExpense(amount: Double, category: String, type: ExpenseType, note: String = "") {
        if (amount <= 0) return
        viewModelScope.launch {
            repository.add(Expense(id = UUID.randomUUID().toString(), amount = amount, category = category, type = type, note = note))
            load()
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.delete(expense.id)
            load()
        }
    }
}
