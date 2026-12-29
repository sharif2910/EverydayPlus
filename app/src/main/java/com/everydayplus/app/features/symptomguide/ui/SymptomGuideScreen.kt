package com.everydayplus.app.features.symptomguide.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val emergencyKeywords = listOf(
    "chest pain", "cant breathe", "can't breathe", "difficulty breathing",
    "severe bleeding", "unconscious", "stroke", "seizure"
)

private val specialtyMap = listOf(
    listOf("tooth", "teeth", "gum") to "Dentist",
    listOf("skin", "rash", "acne", "itch") to "Dermatologist",
    listOf("eye", "vision", "blurry") to "Ophthalmologist",
    listOf("heart", "chest", "palpitation") to "Cardiologist",
    listOf("bone", "joint", "fracture", "sprain") to "Orthopedist",
    listOf("child", "baby", "infant") to "Pediatrician",
    listOf("stomach", "abdomen", "nausea", "digestion") to "Gastroenterologist",
    listOf("throat", "ear", "nose", "sinus") to "ENT Specialist",
    listOf("anxious", "depressed", "stress", "sleep") to "Mental Health Professional"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomGuideScreen() {
    val context = LocalContext.current
    var symptomText by remember { mutableStateOf("") }

    val lower = symptomText.lowercase()
    val isEmergency = emergencyKeywords.any { lower.contains(it) }
    val matches = specialtyMap.filter { (keywords, _) -> keywords.any { lower.contains(it) } }
        .map { it.second }.distinct()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Symptom Guide", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            item {
                Text(
                    "This gives general guidance only \u2014 it is not a diagnosis. Always consult a real doctor.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = symptomText, onValueChange = { symptomText = it },
                    label = { Text("Describe your symptoms") },
                    modifier = Modifier.fillMaxWidth(), minLines = 3
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (isEmergency) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFBE9E7))) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFC62828))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("These symptoms may be serious \u2014 seek emergency care immediately.",
                                color = Color(0xFFC62828))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            items(matches) { specialty ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(specialty, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Button(onClick = {
                            val uri = Uri.parse("geo:0,0?q=" + Uri.encode("$specialty near me"))
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }) {
                            Icon(Icons.Filled.LocalHospital, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Find")
                        }
                    }
                }
            }
        }
    }
}
