package com.everydayplus.app.features.shopping.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.core.theme.Motion
import com.everydayplus.app.features.shopping.data.ShoppingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(viewModel: ShoppingViewModel = viewModel()) {
    var showAddSheet by remember { mutableStateOf(false) }
    val hasChecked = viewModel.items.any { it.isChecked }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shopping List", style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    if (hasChecked) {
                        IconButton(onClick = { viewModel.clearChecked() }) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear checked items")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ShoppingFab(onClick = { showAddSheet = true })
        }
    ) { padding ->
        if (viewModel.items.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Your list is empty", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.items, key = { it.id }) { item ->
                    ShoppingRow(item = item, onToggle = { viewModel.toggleChecked(item) },
                        onDelete = { viewModel.deleteItem(item) })
                }
            }
        }
    }

    if (showAddSheet) {
        AddItemSheet(onDismiss = { showAddSheet = false }, onAdd = { name, qty ->
            viewModel.addItem(name, qty)
            showAddSheet = false
        })
    }
}

@Composable
private fun ShoppingRow(item: ShoppingItem, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = item.isChecked, onCheckedChange = { onToggle() })
            Text(
                "${item.name}${if (item.quantity > 1) " x${item.quantity}" else ""}",
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
                color = if (item.isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete item",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ShoppingFab(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = Motion.standard(Motion.BUTTON_PRESS_DURATION),
        label = "shoppingFabPress"
    )
    FloatingActionButton(onClick = onClick, interactionSource = interactionSource,
        modifier = Modifier.scale(scale), shape = MaterialTheme.shapes.large) {
        Icon(Icons.Filled.Add, contentDescription = "Add item")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddItemSheet(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf(1) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("Add Item", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = name, onValueChange = { name = it },
                placeholder = { Text("Item name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (quantity > 1) quantity-- }) { Text("-", style = MaterialTheme.typography.titleLarge) }
                Text("$quantity", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 12.dp))
                IconButton(onClick = { quantity++ }) { Text("+", style = MaterialTheme.typography.titleLarge) }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = { onAdd(name, quantity) }, modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium, enabled = name.isNotBlank()) {
                Text("Add Item")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
