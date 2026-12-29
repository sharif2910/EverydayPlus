package com.everydayplus.app.features.calculator.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.everydayplus.app.core.theme.Motion

private val buttonRows = listOf(
    listOf("C", "\u232b", "\u00f7"),
    listOf("7", "8", "9", "x"),
    listOf("4", "5", "6", "-"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "=")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = viewModel()) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Calculator", style = MaterialTheme.typography.headlineMedium) })
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    viewModel.display,
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp),
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            buttonRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { label ->
                        CalcButton(
                            label = label,
                            modifier = Modifier.weight(if (label == "0") 2f else 1f),
                            onClick = { handlePress(viewModel, label) }
                        )
                    }
                }
            }
        }
    }
}

private fun handlePress(viewModel: CalculatorViewModel, label: String) {
    when (label) {
        "C" -> viewModel.onClear()
        "\u232b" -> viewModel.onBackspace()
        "=" -> viewModel.onEquals()
        "." -> viewModel.onDecimal()
        "+", "-", "x", "\u00f7" -> viewModel.onOperator(label)
        else -> viewModel.onDigit(label)
    }
}

@Composable
private fun CalcButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = Motion.standard(Motion.BUTTON_PRESS_DURATION),
        label = "calcBtnPress"
    )
    val isOperator = label in listOf("\u00f7", "x", "-", "+", "=")
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier.height(64.dp).scale(scale),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isOperator) MaterialTheme.colorScheme.primary
                             else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (isOperator) MaterialTheme.colorScheme.onPrimary
                           else MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Text(label, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}
