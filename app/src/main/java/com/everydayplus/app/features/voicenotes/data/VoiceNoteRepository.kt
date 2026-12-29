package com.everydayplus.app.features.voicenotes.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class VoiceNote(
    val id: String,
    val label: String,
    val fileName: String,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis()
)

class VoiceNoteRepository(private val context: Context) {

    private val file: File
        get() = File(context.filesDir, "voice_notes.json")

    private val audioDir: File
        get() = File(context.filesDir, "voice_notes").apply { mkdirs() }

    private val gson = Gson()

    fun audioFileFor(note: VoiceNote): File = File(audioDir, note.fileName)

    fun newAudioFile(): File {
        val name = "voice_${System.currentTimeMillis()}.m4a"
        return File(audioDir, name)
    }

    fun getAll(): List<VoiceNote> {
        if (!file.exists()) return emptyList()
        return try {
            val json = file.readText()
            val type = object : TypeToken<List<VoiceNote>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAll(notes: List<VoiceNote>) {
        file.writeText(gson.toJson(notes))
    }

    fun add(note: VoiceNote) {
        val notes = getAll().toMutableList()
        notes.add(0, note)
        saveAll(notes)
    }

    fun delete(id: String) {
        val notes = getAll().toMutableList()
        val toRemove = notes.find { it.id == id }
        if (toRemove != null) {
            audioFileFor(toRemove).delete()
        }
        notes.removeAll { it.id == id }
        saveAll(notes)
    }
}
