package com.everydayplus.app.features.emergency.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.features.emergency.data.EmergencyContact
import com.everydayplus.app.features.emergency.data.EmergencyContactRepository
import kotlinx.coroutines.launch
import java.util.UUID

class EmergencyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EmergencyContactRepository(application)
    var contacts by mutableStateOf<List<EmergencyContact>>(emptyList())
        private set
    init { load() }
    private fun load() { viewModelScope.launch { contacts = repository.getAll() } }
    fun add(name: String, relation: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            repository.add(EmergencyContact(id = UUID.randomUUID().toString(), name = name, relation = relation, phone = phone))
            load()
        }
    }
    fun delete(contact: EmergencyContact) {
        viewModelScope.launch { repository.delete(contact.id); load() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyContactsScreen(viewModel: EmergencyViewModel = viewModel()) {
    val context = LocalContext.current
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Emergency Contacts", style = MaterialTheme.typography.headlineMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "Add contact")
            }
        }
    ) { padding ->
        if (viewModel.contacts.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No emergency contacts yet", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.contacts, key = { it.id }) { contact ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.titleLarge)
                                if (contact.relation.isNotBlank()) {
                                    Text(contact.relation, style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}")))
                            }) {
                                Icon(Icons.Filled.Call, contentDescription = "Call ${contact.name}",
                                    tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { viewModel.delete(contact) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete contact",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddContactSheet(onDismiss = { showAddSheet = false }, onAdd = { name, relation, phone ->
            viewModel.add(name, relation, phone)
            showAddSheet = false
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddContactSheet(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("New Emergency Contact", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = relation, onValueChange = { relation = it },
                label = { Text("Relation (e.g. Mother, Doctor)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it },
                label = { Text("Phone number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { onAdd(name, relation, phone) },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) { Text("Save") }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
