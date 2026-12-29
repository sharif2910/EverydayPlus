package com.everydayplus.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.everydayplus.app.core.navigation.AppNavigation
import com.everydayplus.app.core.security.AppLockPreferences
import com.everydayplus.app.core.security.BiometricLockGate
import com.everydayplus.app.core.theme.EverydayPlusTheme
import com.everydayplus.app.core.theme.ThemePreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val openSos = intent?.getBooleanExtra("open_sos", false) ?: false
        val openNoteEditor = intent?.getBooleanExtra("open_note_editor", false) ?: false
        val openAddTask = intent?.getBooleanExtra("open_add_task", false) ?: false
        val startDestination = when {
            openSos -> "sos"
            openNoteEditor -> "note_editor"
            openAddTask -> "todo"
            else -> "home"
        }

        val activity = this
        setContent {
            var isDarkTheme by remember { mutableStateOf(ThemePreferences.isDarkMode(activity)) }
            EverydayPlusTheme(darkTheme = isDarkTheme) {
                AppRoot(
                    startDestination = startDestination,
                    autoAddTask = openAddTask,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { enabled ->
                        isDarkTheme = enabled
                        ThemePreferences.setDarkMode(activity, enabled)
                    }
                )
            }
        }
    }
}

@Composable
fun AppRoot(
    startDestination: String = "home",
    autoAddTask: Boolean = false,
    isDarkTheme: Boolean = false,
    onToggleTheme: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }
    var isAppUnlocked by remember { mutableStateOf(!AppLockPreferences.isEnabled(context)) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when {
            showSplash -> {
                SplashScreen(onSplashComplete = { showSplash = false })
            }
            !isAppUnlocked -> {
                BiometricLockGate(
                    title = "Everyday+ Locked",
                    subtitle = "Use your fingerprint or screen lock to continue",
                    onUnlocked = { isAppUnlocked = true }
                )
            }
            else -> {
                AppNavigation(
                    startDestination = startDestination,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    autoAddTask = autoAddTask
                )
            }
        }
    }
}

@Composable
private fun SplashScreen(onSplashComplete: () -> Unit) {
    val eOffset = remember { Animatable(73f) }
    val eScale = remember { Animatable(0.5f) }
    val eAlpha = remember { Animatable(0f) }
    val plusOffset = remember { Animatable(-73f) }
    val plusScale = remember { Animatable(0.5f) }
    val plusAlpha = remember { Animatable(0f) }
    val plusGradientT = remember { Animatable(0f) }
    val veryAlpha = remember { Animatable(0f) }
    val veryScale = remember { Animatable(0.88f) }
    val veryOffsetY = remember { Animatable(4f) }
    val ringScale = remember { Animatable(0.85f) }
    val ringAlpha = remember { Animatable(0.45f) }

    LaunchedEffect(Unit) {
        launch { eAlpha.animateTo(1f, tween(385, easing = LinearOutSlowInEasing)) }
        launch { plusAlpha.animateTo(1f, tween(385, easing = LinearOutSlowInEasing)) }
        launch {
            eScale.animateTo(1.06f, tween(385, easing = LinearOutSlowInEasing))
            eScale.animateTo(1f, tween(165))
            eOffset.animateTo(0f, tween(550, easing = FastOutSlowInEasing))
        }
        launch {
            plusScale.animateTo(1.06f, tween(385, easing = LinearOutSlowInEasing))
            plusScale.animateTo(1f, tween(165))
            plusOffset.animateTo(0f, tween(550, easing = FastOutSlowInEasing))
        }
        launch {
            delay(825)
            plusGradientT.animateTo(1f, tween(275))
        }
        launch {
            delay(500)
            veryAlpha.animateTo(1f, tween(700, easing = LinearOutSlowInEasing))
        }
        launch {
            delay(500)
            veryScale.animateTo(1f, tween(700, easing = LinearOutSlowInEasing))
        }
        launch {
            delay(500)
            veryOffsetY.animateTo(0f, tween(700, easing = LinearOutSlowInEasing))
        }
        launch {
            delay(1300)
            ringScale.animateTo(1.6f, tween(900, easing = LinearOutSlowInEasing))
        }
        launch {
            delay(1300)
            ringAlpha.animateTo(0f, tween(900, easing = LinearOutSlowInEasing))
        }
        delay(2400)
        onSplashComplete()
    }

    val darkColor = Color(0xFF2B2824)
    val ringColor = Color(0xFF4A6B5A)
    val plusGradientBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E5AC8), Color(0xFF3B82F6), Color(0xFFE8B46B))
    )

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF7F2)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(220.dp, 70.dp)
                .graphicsLayer {
                    scaleX = ringScale.value
                    scaleY = ringScale.value
                    alpha = ringAlpha.value
                }
                .border(2.dp, ringColor, RoundedCornerShape(40.dp))
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "E",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor,
                modifier = Modifier.graphicsLayer {
                    translationX = eOffset.value.dp.toPx()
                    scaleX = eScale.value
                    scaleY = eScale.value
                    alpha = eAlpha.value
                }
            )
            Text(
                "veryday",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor,
                modifier = Modifier.graphicsLayer {
                    alpha = veryAlpha.value
                    translationY = veryOffsetY.value.dp.toPx()
                    scaleX = veryScale.value
                    scaleY = veryScale.value
                }
            )
            Box(
                modifier = Modifier.graphicsLayer {
                    translationX = plusOffset.value.dp.toPx()
                    scaleX = plusScale.value
                    scaleY = plusScale.value
                    alpha = plusAlpha.value
                }
            ) {
                Text(
                    "+",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkColor,
                    modifier = Modifier.graphicsLayer { alpha = 1f - plusGradientT.value }
                )
                Text(
                    "+",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(brush = plusGradientBrush),
                    modifier = Modifier.graphicsLayer { alpha = plusGradientT.value }
                )
            }
        }
    }
}
