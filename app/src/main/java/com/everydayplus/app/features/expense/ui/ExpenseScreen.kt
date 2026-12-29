package com.everydayplus.app.features.expense.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.features.expense.data.Expense
import com.everydayplus.app.features.expense.data.ExpenseType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(viewModel: ExpenseViewModel = viewModel()) {
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Expenses", style = MaterialTheme.typography.headlineMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "Add transaction")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            item { SummaryCard(viewModel) }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            if (viewModel.categoryTotals.isNotEmpty()) {
                item { CategoryBarChart(viewModel.categoryTotals) }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
            items(viewModel.expenses, key = { it.id }) { expense ->
                ExpenseRow(expense, onDelete = { viewModel.deleteExpense(expense) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showAddSheet) {
        AddExpenseSheet(onDismiss = { showAddSheet = false }, onAdd = { amount, category, type ->
            viewModel.addExpense(amount, category, type)
            showAddSheet = false
        })
    }
}

@Composable
private fun SummaryCard(viewModel: ExpenseViewModel) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("This Month", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$${"%.2f".format(viewModel.balance)}", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column {
                    Text("Income", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$${"%.2f".format(viewModel.monthlyIncome)}", style = MaterialTheme.typography.titleLarge)
                }
                Column {
                    Text("Expenses", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$${"%.2f".format(viewModel.monthlyExpense)}", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun CategoryBarChart(totals: Map<String, Double>) {
    val maxValue = totals.values.maxOrNull() ?: 1.0
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("By Category", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            totals.entries.sortedByDescending { it.value }.forEach { (category, amount) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(category, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(90.dp))
                    Canvas(modifier = Modifier.weight(1f).height(20.dp)) {
                        val fraction = (amount / maxValue).toFloat()
                        drawRect(
                            color = Color(0xFF4A6B5A),
                            size = Size(size.width * fraction, size.height)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("$${"%.0f".format(amount)}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.category, style = MaterialTheme.typography.bodyLarge)
                if (expense.note.isNotBlank()) {
                    Text(expense.note, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                "${if (expense.type == ExpenseType.INCOME) "+" else "-"}$${"%.2f".format(expense.amount)}",
                style = MaterialTheme.typography.titleLarge,
                color = if (expense.type == ExpenseType.INCOME) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete transaction",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseSheet(onDismiss: () -> Unit, onAdd: (Double, String, ExpenseType) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ExpenseType.EXPENSE) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("Add Transaction", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = type == ExpenseType.EXPENSE, onClick = { type = ExpenseType.EXPENSE }, label = { Text("Expense") })
                FilterChip(selected = type == ExpenseType.INCOME, onClick = { type = ExpenseType.INCOME }, label = { Text("Income") })
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = amountText, onValueChange = { amountText = it },
                label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = category, onValueChange = { category = it },
                label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { amountText.toDoubleOrNull()?.let { onAdd(it, category.ifBlank { "General" }, type) } },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = amountText.toDoubleOrNull() != null
            ) {
                Text("Add")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
