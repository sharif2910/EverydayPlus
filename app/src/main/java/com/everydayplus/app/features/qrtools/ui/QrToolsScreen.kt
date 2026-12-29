package com.everydayplus.app.features.qrtools.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun QrToolsScreen() {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                text = { Text("Scan") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                text = { Text("Generate") })
        }
        if (selectedTab == 0) QrScannerScreen() else QrGeneratorScreen()
    }
}
