package com.everydayplus.app.features.vault.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class VaultEntry(
    val id: String,
    val title: String,
    val username: String = "",
    val password: String = "",
    val notes: String = ""
)

class VaultRepository(private val context: Context) {

    private val gson = Gson()

    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "vault_encrypted_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getAll(): List<VaultEntry> {
        val json = prefs.getString("entries", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<VaultEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveAll(entries: List<VaultEntry>) {
        prefs.edit().putString("entries", gson.toJson(entries)).apply()
    }

    fun add(entry: VaultEntry) {
        val entries = getAll().toMutableList()
        entries.add(entry)
        saveAll(entries)
    }

    fun delete(id: String) {
        val entries = getAll().toMutableList()
        entries.removeAll { it.id == id }
        saveAll(entries)
    }
}
