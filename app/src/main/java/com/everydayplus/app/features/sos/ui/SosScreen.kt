package com.everydayplus.app.features.sos.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.everydayplus.app.features.emergency.data.EmergencyContact
import com.everydayplus.app.features.emergency.data.EmergencyContactRepository
import com.everydayplus.app.features.sos.data.SosManager
import com.everydayplus.app.features.sos.data.SosPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosScreen() {
    val context = LocalContext.current
    var showConfirm by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var emergencyNumber by remember { mutableStateOf(SosPreferences.getEmergencyNumber(context)) }
    var contacts by remember { mutableStateOf<List<EmergencyContact>>(emptyList()) }
    var cachedLocation by remember { mutableStateOf<String?>(null) }

    var hasSmsPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED)
    }
    var hasLocationPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionsGranted = hasSmsPermission && hasLocationPermission

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasSmsPermission = results[Manifest.permission.SEND_SMS] ?: hasSmsPermission
        hasLocationPermission = results[Manifest.permission.ACCESS_FINE_LOCATION] ?: hasLocationPermission
        if (!hasSmsPermission || !hasLocationPermission) {
            statusText = "SMS and location permissions are required to send an SOS alert"
        }
    }

    LaunchedEffect(Unit) {
        contacts = EmergencyContactRepository(context).getAll()
        if (!permissionsGranted) {
            permissionLauncher.launch(arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION))
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            SosManager.getLocationText(context) { cachedLocation = it }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("SOS", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = emergencyNumber,
                onValueChange = { emergencyNumber = it; SosPreferences.setEmergencyNumber(context, it) },
                label = { Text("Local emergency number (e.g. 999, 911)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
            FilledIconButton(
                onClick = {
                    if (permissionsGranted) {
                        showConfirm = true
                    } else {
                        permissionLauncher.launch(arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION))
                    }
                },
                modifier = Modifier.size(160.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFD94A4A))
            ) {
                Icon(Icons.Filled.Warning, contentDescription = "Send SOS alert",
                    tint = Color.White, modifier = Modifier.size(72.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                if (permissionsGranted) "Tap to send SOS alert" else "Tap to grant SMS & location permission",
                style = MaterialTheme.typography.titleMedium
            )
            statusText?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (emergencyNumber.isNotBlank()) {
                Button(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$emergencyNumber"))) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94A4A))
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call $emergencyNumber")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (contacts.isNotEmpty()) {
                Text("Message a contact on WhatsApp", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                contacts.forEach { contact ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = MaterialTheme.shapes.medium) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(contact.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                val message = SosManager.buildAlertMessage(cachedLocation ?: "(location unavailable)")
                                val opened = SosManager.openWhatsAppWithAlert(context, contact.phone, message)
                                if (!opened) statusText = "WhatsApp isn't installed"
                            }) {
                                Icon(Icons.Filled.Chat, contentDescription = "Message ${contact.name} on WhatsApp",
                                    tint = Color(0xFF4A6B5A))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Send SOS Alert?") },
            text = { Text("This will send your location to all saved emergency contacts via SMS.") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    SosManager.sendSosAlert(context) { success ->
                        statusText = if (success) "Alert sent to your contacts" else "Failed \u2014 check contacts & permissions"
                    }
                }) { Text("Send Now") }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancel") } }
        )
    }
}
