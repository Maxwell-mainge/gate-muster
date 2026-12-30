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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.gatemuster.app.domain.model.LookupResult
import com.gatemuster.app.presentation.components.ResultCard
import com.gatemuster.app.presentation.theme.StatusBlocked
import com.gatemuster.app.presentation.viewmodel.GateViewModel
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.gatemuster.app.presentation.components.SuccessCard
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun GateScreen(vm: GateViewModel, onSettings: () -> Unit, onScan: () -> Unit, focusOnEntry: Boolean) {
    val focus = remember { FocusRequester() }
    // No keyboard when returning with a scan, or it would cover the result
    LaunchedEffect(Unit) { if (focusOnEntry) focus.requestFocus() }
    val keyboard = LocalSoftwareKeyboardController.current
    val scroll = rememberScrollState()
    val search = {
        keyboard?.hide()
        vm.search()
    }
    LaunchedEffect(vm.result, vm.success, vm.punchError) {
        if (vm.result != null || vm.success != null) {
            delay(350)  // let the keyboard finish closing
            scroll.animateScrollTo(scroll.maxValue)
        }
    }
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
        Column(
            Modifier.weight(1f).verticalScroll(scroll).imePadding()
                .navigationBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("DEMO: simulated data", color = MaterialTheme.colorScheme.primary)
            Text("Employee Verification", style = MaterialTheme.typography.titleLarge)
            Text("Enter or scan the employee's National ID.")
            OutlinedTextField(
                vm.field, vm::onInput, Modifier.fillMaxWidth().focusRequester(focus),
                singleLine = true,
                textStyle = TextStyle(fontSize = 24.sp, textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = { search() })
            )
            Button(search, Modifier.fillMaxWidth().height(52.dp), enabled = vm.busy == null,
                shape = MaterialTheme.shapes.medium) {
                Icon(Icons.Filled.Search, null)
                Text("  Search")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton({ keyboard?.hide(); onScan() }, Modifier.weight(1f),
                    enabled = vm.busy == null) { Text("Scan") }
                TextButton(vm::clear, Modifier.weight(1f), enabled = vm.busy == null) { Text("Clear") }
            }
            val offline = (vm.result as? LookupResult.Failed)?.code == "NETWORK"
            Text(
                when {
                    vm.busy != null -> vm.busy!!
                    offline -> "Connection error"
                    else -> "Ready for next casual"
                },
                color = if (offline) StatusBlocked else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (vm.busy != null) LinearProgressIndicator(Modifier.fillMaxWidth())
            vm.success?.let { SuccessCard(it) }
            vm.punchError?.let { ResultCard(it) }
            vm.result?.let { ResultCard(it) }
            val found = vm.result as? LookupResult.Found
            if (vm.canConfirm && found != null) Button(
                vm::confirm, Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium
            ) { Text("Confirm ${found.actionLabel}") }
        }
    }
}
