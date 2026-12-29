package com.everydayplus.app.features.feedback.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.everydayplus.app.features.feedback.data.FeedbackSender
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen() {
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Report a Problem", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Text(
                "Found a bug or have a suggestion? Let us know below.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Describe the issue") },
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                minLines = 6
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    scope.launch {
                        isSending = true
                        statusText = null
                        val success = FeedbackSender.sendFeedback(message)
                        isSending = false
                        statusText = if (success) {
                            message = ""
                            "Thanks \u2014 your feedback was sent"
                        } else {
                            "Couldn't send feedback \u2014 please check your connection and try again"
                        }
                    }
                },
                enabled = message.isNotBlank() && !isSending,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(if (isSending) "Sending..." else "Send Feedback")
            }
            statusText?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
