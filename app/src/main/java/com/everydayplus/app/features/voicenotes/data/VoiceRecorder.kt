package com.everydayplus.app.features.voicenotes.data

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceRecorder {
    private var mediaRecorder: MediaRecorder? = null
    private var startTime: Long = 0L

    fun start(context: Context, outputFile: File): Boolean {
        return try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setOutputFile(outputFile.absolutePath)
            recorder.prepare()
            recorder.start()
            mediaRecorder = recorder
            startTime = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            mediaRecorder = null
            false
        }
    }

    fun stop(): Long {
        val duration = System.currentTimeMillis() - startTime
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        } catch (e: Exception) {
            // Recorder may already be in an invalid state; nothing more to do
        }
        mediaRecorder = null
        return duration
    }

    fun cancel() {
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        } catch (e: Exception) {
            // Ignore - we're abandoning this recording anyway
        }
        mediaRecorder = null
    }
}

class VoicePlayer {
    private var player: MediaPlayer? = null

    fun play(filePath: String, onComplete: () -> Unit) {
        stop()
        try {
            val p = MediaPlayer()
            p.setDataSource(filePath)
            p.setOnCompletionListener {
                stop()
                onComplete()
            }
            p.prepare()
            p.start()
            player = p
        } catch (e: Exception) {
            onComplete()
        }
    }

    fun stop() {
        try {
            player?.stop()
            player?.release()
        } catch (e: Exception) {
            // Player may already be released or in an invalid state
        }
        player = null
    }

    fun isPlaying(): Boolean = player?.isPlaying == true
}
