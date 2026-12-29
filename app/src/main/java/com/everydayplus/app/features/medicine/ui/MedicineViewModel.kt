package com.everydayplus.app.features.medicine.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.everydayplus.app.features.medicine.data.Medicine
import com.everydayplus.app.features.medicine.data.MedicineRepository
import kotlinx.coroutines.launch
import java.util.UUID

class MedicineViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MedicineRepository(application)

    var medicines by mutableStateOf<List<Medicine>>(emptyList())
        private set

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            medicines = repository.getAll()
        }
    }

    fun addMedicine(name: String, dosage: String, howToTake: String, photoPath: String?, scannedText: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.add(
                Medicine(
                    id = UUID.randomUUID().toString(), name = name, dosage = dosage,
                    howToTake = howToTake, photoPath = photoPath, scannedLabelText = scannedText
                )
            )
            load()
        }
    }

    fun markTaken(medicine: Medicine) {
        viewModelScope.launch {
            repository.markDoseTaken(medicine.id)
            load()
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.delete(medicine.id)
            load()
        }
    }
}
