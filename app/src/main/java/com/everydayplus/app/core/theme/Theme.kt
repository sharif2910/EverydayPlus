package com.everydayplus.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.materialkolor.rememberDynamicColorScheme

// Seed color: our moss/sage green - MaterialKolor (Google's M3 HCT
// algorithm) expands this into a full, accessibility-checked tonal
// palette for every color role, in both light and dark mode.
val SeedGreen = AccentColor

@Composable
fun EverydayPlusTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = rememberDynamicColorScheme(
        seedColor = SeedGreen,
        isDark = darkTheme
    )
    MaterialTheme(
        colorScheme = colors,
        typography = EverydayTypography,
        shapes = EverydayShapes,
        content = content
    )
}
