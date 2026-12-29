package com.everydayplus.app.features.feedback.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object FeedbackSender {

    private const val ENDPOINT = "https://formsubmit.co/minhaz1212thanvi@gmail.com"

    suspend fun sendFeedback(message: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val encodedMessage = URLEncoder.encode(message, "UTF-8")
            val encodedSubject = URLEncoder.encode("Everyday+ Feedback", "UTF-8")
            val body = "message=$encodedMessage&_subject=$encodedSubject&_captcha=false"

            connection.outputStream.use { it.write(body.toByteArray()) }
            val code = connection.responseCode
            code in 200..299
        } catch (e: Exception) {
            false
        }
    }
}
