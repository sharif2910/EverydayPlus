package com.everydayplus.app.features.doctools.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun DocumentToolsScreen() {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Scan to PDF") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Images to PDF") })
        }
        if (selectedTab == 0) ScanToPdfTab() else ImagesToPdfTab()
    }
}

@Composable
private fun ScanToPdfTab() {
    val context = LocalContext.current
    var resultPath by remember { mutableStateOf<String?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && photoUri != null) {
            val bitmap = DocumentUtils.uriToBitmap(context, photoUri!!)
            if (bitmap != null) {
                val file = DocumentUtils.createPdfFromImages(context, listOf(bitmap), "scan_${System.currentTimeMillis()}")
                resultPath = file?.absolutePath
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = {
                val dir = File(context.filesDir, "scan_temp").apply { mkdirs() }
                val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
                val uri = FileProvider.getUriForFile(context, "com.everydayplus.app.fileprovider", file)
                photoUri = uri
                cameraLauncher.launch(uri)
            }) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan Document")
            }
            resultPath?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Saved: $it", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ImagesToPdfTab() {
    val context = LocalContext.current
    var resultPath by remember { mutableStateOf<String?>(null) }
    var selectedCount by remember { mutableStateOf(0) }

    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedCount = uris.size
            val bitmaps = uris.mapNotNull { DocumentUtils.uriToBitmap(context, it) }
            if (bitmaps.isNotEmpty()) {
                val file = DocumentUtils.createPdfFromImages(context, bitmaps, "images_${System.currentTimeMillis()}")
                resultPath = file?.absolutePath
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = {
                pickLauncher.launch(
                    androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Choose Images")
            }
            if (selectedCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("$selectedCount image(s) selected", style = MaterialTheme.typography.bodyMedium)
            }
            resultPath?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Saved: $it", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
