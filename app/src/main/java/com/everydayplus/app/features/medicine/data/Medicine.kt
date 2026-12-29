package com.everydayplus.app.features.medicine.data

data class Medicine(
    val id: String,
    val name: String,
    val dosage: String = "",
    val howToTake: String = "",
    val photoPath: String? = null,
    val scannedLabelText: String? = null,
    val times: List<String> = emptyList(),
    val doseHistory: List<String> = emptyList()
)
