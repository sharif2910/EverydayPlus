package com.everydayplus.app.features.sos.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import com.google.android.gms.location.LocationServices
import com.everydayplus.app.features.emergency.data.EmergencyContactRepository

object SosPreferences {
    private const val PREFS = "sos_prefs"
    private const val KEY_EMERGENCY_NUMBER = "emergency_number"

    fun getEmergencyNumber(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_EMERGENCY_NUMBER, "") ?: ""
    }

    fun setEmergencyNumber(context: Context, number: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_EMERGENCY_NUMBER, number).apply()
    }
}

object SosManager {

    fun buildAlertMessage(locationText: String): String =
        "I am in danger, need urgent help. My location: $locationText"

    @SuppressLint("MissingPermission")
    fun getLocationText(context: Context, onResult: (String) -> Unit) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.lastLocation.addOnSuccessListener { location ->
            val text = if (location != null) {
                "https://maps.google.com/?q=${location.latitude},${location.longitude}"
            } else {
                "(location unavailable)"
            }
            onResult(text)
        }.addOnFailureListener {
            onResult("(location unavailable)")
        }
    }

    @SuppressLint("MissingPermission")
    fun sendSosAlert(context: Context, onDone: (Boolean) -> Unit) {
        val contacts = EmergencyContactRepository(context).getAll()
        if (contacts.isEmpty()) {
            onDone(false)
            return
        }
        getLocationText(context) { locationText ->
            val message = buildAlertMessage(locationText)
            try {
                val smsManager = SmsManager.getDefault()
                contacts.forEach { contact ->
                    smsManager.sendTextMessage(contact.phone, null, message, null, null)
                }
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }

    fun openWhatsAppWithAlert(context: Context, phone: String, message: String): Boolean {
        return try {
            val uri = Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}")
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            true
        } catch (e: Exception) {
            false
        }
    }
}
