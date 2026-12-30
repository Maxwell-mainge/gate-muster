package com.gatemuster.app.presentation.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.gatemuster.app.R
import com.gatemuster.app.presentation.theme.StatusBlocked
import com.gatemuster.app.presentation.theme.StatusSuccess
import com.gatemuster.app.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(vm: SettingsViewModel, onBack: (() -> Unit)?, onDone: () -> Unit) {
    val s by vm.state.collectAsState()
    var showPassword by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Image(painterResource(R.drawable.ic_launcher), "Gate Muster", Modifier.size(56.dp))
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text("Connect this phone to the Gate Muster server.")

        Text("Server", style = MaterialTheme.typography.titleLarge)
        Field("Server URL", s.url, s.urlError, vm::onUrl, !s.loading, KeyboardType.Uri)

        Text("Account", style = MaterialTheme.typography.titleLarge)
        Field("Username", s.username, s.userError, vm::onUser, !s.loading)
        Field("Password", s.password, s.passError, vm::onPass, !s.loading, KeyboardType.Password,
            if (showPassword) VisualTransformation.None else PasswordVisualTransformation()) {
            IconButton({ showPassword = !showPassword }) {
                Icon(if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    if (showPassword) "Hide password" else "Show password")
            }
        }

        Text("Preferences", style = MaterialTheme.typography.titleLarge)
        Toggle("Auto-punch", "Record an allowed punch without confirmation", s.autoPunch, vm::onAutoPunch)
        Toggle("Sound feedback", "Play tones for results and errors", s.sound, vm::onSound)

        s.message?.let { Text(it, color = if (s.success) StatusSuccess else StatusBlocked) }
        Button({ vm.save(onDone) }, Modifier.fillMaxWidth().height(52.dp),
            enabled = !s.loading, shape = MaterialTheme.shapes.medium) {
            if (s.loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("Save & Test Connection")
        }
        OutlinedButton(onDone, Modifier.fillMaxWidth().height(52.dp),
            enabled = !s.loading, shape = MaterialTheme.shapes.medium) { Text("Explore Demo Mode") }
    }
}

@Composable
private fun Field(
    label: String, value: String, error: String?, onChange: (String) -> Unit, enabled: Boolean,
    keyboard: KeyboardType = KeyboardType.Text,
    transformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) = OutlinedTextField(
    value, onChange, Modifier.fillMaxWidth(), enabled = enabled, singleLine = true,
    label = { Text(label) }, isError = error != null,
    supportingText = error?.let { { Text(it) } },
    keyboardOptions = KeyboardOptions(keyboardType = keyboard, autoCorrectEnabled = false),
    visualTransformation = transformation, trailingIcon = trailing
)

@Composable
private fun Toggle(title: String, detail: String, on: Boolean, onChange: (Boolean) -> Unit) =
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(on, onChange)
    }
