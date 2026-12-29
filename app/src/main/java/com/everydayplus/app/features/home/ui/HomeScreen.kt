package com.everydayplus.app.features.home.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.everydayplus.app.core.theme.Motion

data class HomeTool(val id: String, val label: String, val icon: ImageVector)

private val availableTools = listOf(
    HomeTool("sos", "SOS", Icons.Filled.Warning),
    HomeTool("notes", "Notes", Icons.Filled.Description),
    HomeTool("todo", "To-do", Icons.Filled.CheckCircle),
    HomeTool("calculator", "Calculator", Icons.Filled.Calculate),
    HomeTool("flashlight", "Flashlight", Icons.Filled.FlashlightOn),
    HomeTool("timer", "Timer", Icons.Filled.Timer),
    HomeTool("shopping", "Shopping List", Icons.Filled.ShoppingCart),
    HomeTool("unitconverter", "Unit Converter", Icons.Filled.SwapHoriz),
    HomeTool("qrtools", "QR Tools", Icons.Filled.QrCodeScanner),
    HomeTool("habits", "Habits", Icons.Filled.Loop),
    HomeTool("expenses", "Expenses", Icons.Filled.AttachMoney),
    HomeTool("savings", "Savings Goals", Icons.Filled.Savings),
    HomeTool("water", "Water", Icons.Filled.WaterDrop),
    HomeTool("medicine_list", "Medicine", Icons.Filled.MedicalServices),
    HomeTool("symptomguide", "Symptom Guide", Icons.Filled.HealthAndSafety),
    HomeTool("bmi", "BMI Calculator", Icons.Filled.MonitorWeight),
    HomeTool("sleep", "Sleep", Icons.Filled.Bedtime),
    HomeTool("journal", "Journal", Icons.Filled.Book),
    HomeTool("voicenotes", "Voice Notes", Icons.Filled.Mic),
    HomeTool("vault", "Password Vault", Icons.Filled.VpnKey),
    HomeTool("security_settings", "Settings", Icons.Filled.Settings),
    HomeTool("doctools", "Document Tools", Icons.Filled.DocumentScanner),
    HomeTool("reminders", "Reminders", Icons.Filled.Cake),
    HomeTool("quotes", "Daily Quote", Icons.Filled.FormatQuote),
    HomeTool("emergency", "Emergency Contacts", Icons.Filled.ContactPhone),
    HomeTool("backup", "Backup & Restore", Icons.Filled.Backup),
    HomeTool("feedback", "Report a Problem", Icons.Filled.Feedback)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpenTool: (String) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HomeLogoBadge()
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Everyday+", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(availableTools, key = { it.id }) { tool ->
                ToolCard(tool = tool, onClick = { onOpenTool(tool.id) })
            }
        }
    }
}

@Composable
private fun HomeLogoBadge() {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(Color(0xFF1A1816), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(40.dp, 27.dp)) {
            val white = Color(0xFFFFFFFF)
            drawRect(color = white, topLeft = Offset(0f, 0f), size = Size(5.dp.toPx(), 27.dp.toPx()))
            drawRect(color = white, topLeft = Offset(0f, 0f), size = Size(17.dp.toPx(), 5.dp.toPx()))
            drawRect(color = white, topLeft = Offset(0f, 11.dp.toPx()), size = Size(14.dp.toPx(), 5.dp.toPx()))
            drawRect(color = white, topLeft = Offset(0f, 22.dp.toPx()), size = Size(17.dp.toPx(), 5.dp.toPx()))

            val plusGradient = Brush.linearGradient(
                colors = listOf(Color(0xFF1E5AC8), Color(0xFF3B82F6), Color(0xFFE8B46B)),
                start = Offset(23.dp.toPx(), 27.dp.toPx()),
                end = Offset(40.dp.toPx(), 0f)
            )
            drawRect(brush = plusGradient, topLeft = Offset(29.dp.toPx(), 0f), size = Size(5.dp.toPx(), 27.dp.toPx()))
            drawRect(brush = plusGradient, topLeft = Offset(23.dp.toPx(), 11.dp.toPx()), size = Size(17.dp.toPx(), 5.dp.toPx()))
        }
    }
}

@Composable
private fun ToolCard(tool: HomeTool, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = Motion.standard(Motion.BUTTON_PRESS_DURATION),
        label = "toolCardPress"
    )
    val isSos = tool.id == "sos"

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier.aspectRatio(1.1f).scale(scale),
        shape = MaterialTheme.shapes.large,
        colors = if (isSos) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                 else CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                tool.icon,
                contentDescription = null,
                tint = if (isSos) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(tool.label, style = MaterialTheme.typography.titleLarge)
        }
    }
}
