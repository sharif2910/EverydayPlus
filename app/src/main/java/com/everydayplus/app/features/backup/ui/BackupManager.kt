package com.everydayplus.app.features.backup.ui

import android.content.Context
import com.google.gson.Gson
import java.io.File

// Vault is intentionally excluded - it has its own Keystore encryption
// and mixing it into a plaintext-adjacent backup file would weaken that.
private val backedUpFiles = listOf(
    "notes.json", "tasks.json", "shopping.json", "habits.json",
    "expenses.json", "savings_goals.json", "water.json", "medicines.json",
    "reminders.json", "sleep.json", "journal.json", "emergency_contacts.json"
)

object BackupManager {

    private val gson = Gson()

    fun createBackupJson(context: Context): String {
        val bundle = mutableMapOf<String, String>()
        backedUpFiles.forEach { name ->
            val file = File(context.filesDir, name)
            if (file.exists()) {
                bundle[name] = file.readText()
            }
        }
        return gson.toJson(bundle)
    }

    fun restoreFromJson(context: Context, json: String): Boolean {
        return try {
            val type = object : com.google.gson.reflect.TypeToken<Map<String, String>>() {}.type
            val bundle: Map<String, String> = gson.fromJson(json, type) ?: return false
            bundle.forEach { (name, content) ->
                if (backedUpFiles.contains(name)) {
                    File(context.filesDir, name).writeText(content)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
