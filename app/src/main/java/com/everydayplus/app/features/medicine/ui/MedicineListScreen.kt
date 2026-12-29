package com.everydayplus.app.features.medicine.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineListScreen(onAddMedicine: () -> Unit, viewModel: MedicineViewModel = viewModel()) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medicine", style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    IconButton(onClick = {
                        val uri = Uri.parse("geo:0,0?q=" + Uri.encode("pharmacy near me"))
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }) {
                        Icon(Icons.Filled.LocalPharmacy, contentDescription = "Find nearby pharmacies")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMedicine, shape = MaterialTheme.shapes.large) {
                Icon(Icons.Filled.Add, contentDescription = "Add medicine")
            }
        }
    ) { padding ->
        if (viewModel.medicines.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No medicines added yet", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.medicines, key = { it.id }) { medicine ->
                    MedicineCard(medicine = medicine, onMarkTaken = { viewModel.markTaken(medicine) },
                        onDelete = { viewModel.deleteMedicine(medicine) })
                }
            }
        }
    }
}
