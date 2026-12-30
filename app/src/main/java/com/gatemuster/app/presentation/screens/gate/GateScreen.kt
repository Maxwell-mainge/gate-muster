package com.gatemuster.app.presentation.screens.gate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Phase 1 placeholder: proves the theme and live clock work. */
@Composable
fun GateScreen(onSettings: () -> Unit) {
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            delay(1000)
            value = LocalDateTime.now()
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).statusBarsPadding().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Gate Muster", style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text(now.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                style = MaterialTheme.typography.titleLarge)
            IconButton(onSettings) { Icon(Icons.Filled.Settings, "Settings") }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.primary))
        Text("DEMO: simulated data, nothing is sent to a server.", Modifier.padding(20.dp),
            color = MaterialTheme.colorScheme.primary)
    }
}
