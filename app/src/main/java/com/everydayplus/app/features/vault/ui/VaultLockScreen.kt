package com.everydayplus.app.features.vault.ui

import androidx.compose.runtime.Composable
import com.everydayplus.app.core.security.BiometricLockGate

@Composable
fun VaultLockScreen(onUnlocked: () -> Unit) {
    BiometricLockGate(
        title = "Password Vault Locked",
        subtitle = "Use your fingerprint or screen lock",
        onUnlocked = onUnlocked
    )
}
