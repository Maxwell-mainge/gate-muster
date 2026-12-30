package com.gatemuster.app.presentation.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gatemuster.app.di.AppContainer
import com.gatemuster.app.presentation.screens.gate.GateScreen
import com.gatemuster.app.presentation.screens.scanner.ScannerScreen
import com.gatemuster.app.presentation.screens.settings.SettingsScreen
import com.gatemuster.app.presentation.viewmodel.GateViewModel
import com.gatemuster.app.presentation.viewmodel.SettingsViewModel

@Composable
fun AppNavigation(container: AppContainer) {
    val start by produceState<String?>(null) {
        value = if (container.settings.load().isConfigured) "gate" else "settings"
    }
    val nav = rememberNavController()
    var scanned by remember { mutableStateOf<String?>(null) }
    NavHost(nav, startDestination = start ?: return) {
        composable("gate") {
            val vm: GateViewModel = viewModel(factory = viewModelFactory {
                initializer { GateViewModel(
                    container.repository, { container.settings.load().autoPunch }, container.unconfirmed
                ) }
            })
            LaunchedEffect(scanned) {
                scanned?.let { vm.onScanned(it); scanned = null }
            }
            GateScreen(
                vm,
                onSettings = { nav.navigate("settings") { launchSingleTop = true } },
                onScan = { nav.navigate("scanner") { launchSingleTop = true } },
                focusOnEntry = scanned == null
            )
        }
        composable("scanner") {
            ScannerScreen(
                onCode = { scanned = it; nav.popBackStack("gate", false) },
                onClose = { nav.popBackStack("gate", false) }
            )
        }
        composable("settings") {
            val vm: SettingsViewModel = viewModel(factory = viewModelFactory {
                initializer { SettingsViewModel(container.settings, container.repository) }
            })
            val fromGate = nav.previousBackStackEntry != null
            SettingsScreen(
                vm,
                onBack = if (fromGate) ({ nav.popBackStack(); Unit }) else null,
                onDone = {
                    nav.navigate("gate") { popUpTo(nav.graph.id) { inclusive = true } }
                }
            )
        }
    }
}
