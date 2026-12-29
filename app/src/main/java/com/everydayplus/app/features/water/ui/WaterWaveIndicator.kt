package com.everydayplus.app.features.water.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.sin

@Composable
fun WaterWaveIndicator(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress, animationSpec = tween(700), label = "waterProgress"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "waveTransition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(3000, easing = LinearEasing)),
        label = "wavePhase"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val circlePath = Path().apply {
                addOval(Rect(center = center, radius = radius))
            }
            clipPath(circlePath) {
                drawCircle(color = Color(0xFFE6ECE9), radius = radius, center = center)

                val waveHeight = 14f
                val waterLevelY = size.height * (1f - animatedProgress)
                val wavePath = Path().apply {
                    moveTo(0f, waterLevelY)
                    var x = 0f
                    while (x <= size.width) {
                        val y = waterLevelY + waveHeight * sin((x / size.width * 2 * Math.PI) + wavePhase).toFloat()
                        lineTo(x, y)
                        x += 6f
                    }
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = wavePath, color = Color(0xFF4A6B5A))
            }
        }
        Text(
            "${(animatedProgress * 100).toInt()}%",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
