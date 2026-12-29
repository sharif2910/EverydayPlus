package com.everydayplus.app.features.security.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.everydayplus.app.core.security.AppLockPreferences
import com.everydayplus.app.features.update.data.UpdateChecker
import com.everydayplus.app.features.update.data.UpdateResult
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySettingsScreen(
    isDarkTheme: Boolean = false,
    onToggleTheme: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var appLockEnabled by remember { mutableStateOf(AppLockPreferences.isEnabled(context)) }

    var isChecking by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateResult?>(null) }
    var showInstallPermissionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Switch between light and dark appearance",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isDarkTheme, onCheckedChange = onToggleTheme)
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text("Security", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("App Lock", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Require fingerprint or screen lock to open Everyday+",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = appLockEnabled,
                    onCheckedChange = {
                        appLockEnabled = it
                        AppLockPreferences.setEnabled(context, it)
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text("Updates", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Current version: ${UpdateChecker.currentVersionName(context)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val result = updateResult) {
                is UpdateResult.Available -> {
                    Text("Version ${result.version} is available", style = MaterialTheme.typography.bodyLarge)
                    if (!result.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(result.notes, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (!UpdateChecker.canInstallPackages(context)) {
                                showInstallPermissionDialog = true
                            } else {
                                scope.launch {
                                    isDownloading = true
                                    val file = UpdateChecker.downloadApk(context, result.downloadUrl)
                                    isDownloading = false
                                    if (file != null) {
                                        UpdateChecker.installApk(context, file)
                                    } else {
                                        updateResult = UpdateResult.Error("Download failed \u2014 please try again")
                                    }
                                }
                            }
                        },
                        enabled = !isDownloading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Filled.SystemUpdate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isDownloading) "Downloading..." else "Download & Install")
                    }
                }
                is UpdateResult.UpToDate -> {
                    Text("You're on the latest version", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is UpdateResult.Error -> {
                    Text(result.message, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error)
                }
                null -> {}
            }

            if (updateResult == null || updateResult is UpdateResult.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isChecking = true
                            updateResult = UpdateChecker.checkForUpdate(context)
                            isChecking = false
                        }
                    },
                    enabled = !isChecking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isChecking) "Checking..." else "Check for Updates")
                }
            }
        }
    }

    if (showInstallPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showInstallPermissionDialog = false },
            title = { Text("Permission Needed") },
            text = { Text("To install updates, allow Everyday+ to install unknown apps in the next screen.") },
            confirmButton = {
                TextButton(onClick = {
                    showInstallPermissionDialog = false
                    val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                }) { Text("Open Settings") }
            },
            dismissButton = { TextButton(onClick = { showInstallPermissionDialog = false }) { Text("Cancel") } }
        )
    }
}
