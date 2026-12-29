package com.everydayplus.app.features.medicine.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.everydayplus.app.core.theme.Motion
import com.everydayplus.app.features.medicine.data.Medicine
import kotlinx.coroutines.launch

@Composable
fun MedicineCard(medicine: Medicine, onMarkTaken: () -> Unit, onDelete: () -> Unit) {
    val scope = rememberCoroutineScope()
    val checkScale = remember { Animatable(1f) }
    val takenToday = medicine.doseHistory.lastOrNull()?.startsWith(
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    ) == true

    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.MedicalServices, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(medicine.name, style = MaterialTheme.typography.titleLarge)
                if (medicine.dosage.isNotBlank()) {
                    Text(medicine.dosage, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(
                onClick = {
                    onMarkTaken()
                    scope.launch {
                        checkScale.animateTo(1.4f, tween(Motion.BUTTON_PRESS_DURATION))
                        checkScale.animateTo(1f, tween(Motion.BUTTON_PRESS_DURATION))
                    }
                },
                modifier = Modifier.scale(checkScale.value)
            ) {
                Icon(
                    Icons.Filled.CheckCircle, contentDescription = "Mark dose taken",
                    tint = if (takenToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete medicine",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
