package com.everydayplus.app.features.quotes.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.everydayplus.app.core.theme.Motion
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesScreen() {
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    var quoteIndex by remember { mutableStateOf(dayOfYear % dailyQuotes.size) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = Motion.standard(Motion.BUTTON_PRESS_DURATION),
        label = "shufflePress"
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Daily Quote", style = MaterialTheme.typography.headlineMedium) }) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).padding(24.dp).fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "\u201c${dailyQuotes[quoteIndex]}\u201d",
                        style = MaterialTheme.typography.headlineMedium.copy(fontStyle = FontStyle.Italic),
                        modifier = Modifier.padding(24.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                IconButton(
                    onClick = { quoteIndex = (0 until dailyQuotes.size).random() },
                    interactionSource = interactionSource,
                    modifier = Modifier.scale(scale)
                ) {
                    Icon(Icons.Filled.Shuffle, contentDescription = "Show another quote",
                        tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
