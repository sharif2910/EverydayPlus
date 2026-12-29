package com.everydayplus.app.features.expense.data

enum class ExpenseType { INCOME, EXPENSE }

data class Expense(
    val id: String,
    val amount: Double,
    val category: String,
    val note: String = "",
    val type: ExpenseType = ExpenseType.EXPENSE,
    val date: Long = System.currentTimeMillis()
)
