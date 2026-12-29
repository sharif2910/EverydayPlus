package com.everydayplus.app.features.medicine.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(onBack: () -> Unit, viewModel: MedicineViewModel = viewModel()) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var howToTake by remember { mutableStateOf("") }
    var photoFile by remember { mutableStateOf<File?>(null) }
    var scannedText by remember { mutableStateOf<String?>(null) }
    var scanStatus by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = photoFile
        if (!success || file == null) {
            photoFile = null
            return@rememberLauncherForActivityResult
        }
        scanStatus = "Reading label..."
        try {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            val bitmap = BitmapFactory.decodeFile(file.absolutePath, options)
            if (bitmap == null) {
                scanStatus = "Couldn't read the photo"
            } else {
                val image = InputImage.fromBitmap(bitmap, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        scannedText = result.text.ifBlank { null }
                        scanStatus = if (result.text.isBlank()) "No text found on the label" else "Label text captured"
                    }
                    .addOnFailureListener {
                        scanStatus = "Couldn't read the label text"
                    }
            }
        } catch (e: Exception) {
            scanStatus = "Couldn't read the label text"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Medicine", style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize().verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Medicine name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = dosage, onValueChange = { dosage = it },
                label = { Text("Dosage (e.g. 500 mg)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = howToTake, onValueChange = { howToTake = it },
                label = { Text("How to take (e.g. after meals)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    val dir = File(context.filesDir, "medicine_photos").apply { mkdirs() }
                    val file = File(dir, "med_${System.currentTimeMillis()}.jpg")
                    photoFile = file
                    val uri = FileProvider.getUriForFile(context, "com.everydayplus.app.fileprovider", file)
                    cameraLauncher.launch(uri)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (photoFile == null) "Photograph the label" else "Retake photo")
            }
            scanStatus?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
            scannedText?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Text read from the label", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Unverified \u2014 always check the physical package and ask a pharmacist or doctor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.addMedicine(name, dosage, howToTake, photoFile?.takeIf { it.exists() }?.absolutePath, scannedText)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium,
                enabled = name.isNotBlank()
            ) { Text("Save Medicine") }
        }
    }
}
