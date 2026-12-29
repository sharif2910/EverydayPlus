package com.everydayplus.app.features.timer.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.core.theme.Motion

private val presets = listOf(60, 300, 600, 900)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(viewModel: TimerViewModel = viewModel()) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Timer", style = MaterialTheme.typography.headlineMedium) })
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    formatTime(viewModel.remainingSeconds),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 56.sp)
                )
            }

            if (!viewModel.isRunning) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                    presets.forEach { seconds ->
                        FilterChip(
                            selected = viewModel.totalSeconds == seconds,
                            onClick = { viewModel.setDuration(seconds) },
                            label = { Text(formatTime(seconds)) }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(bottom = 20.dp)) {
                TimerActionButton(
                    icon = if (viewModel.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (viewModel.isRunning) "Pause" else "Start",
                    onClick = { if (viewModel.isRunning) viewModel.pause() else viewModel.start() },
                    isPrimary = true
                )
                TimerActionButton(
                    icon = Icons.Filled.Refresh,
                    contentDescription = "Reset",
                    onClick = { viewModel.reset() },
                    isPrimary = false
                )
            }

            if (viewModel.isFinished) {
                Text("Time's up!", style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}

@Composable
private fun TimerActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isPrimary: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = Motion.standard(Motion.BUTTON_PRESS_DURATION),
        label = "timerBtnPress"
    )
    FilledIconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier.size(72.dp).scale(scale),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (isPrimary) MaterialTheme.colorScheme.primary
                              else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(32.dp)
        )
    }
}
