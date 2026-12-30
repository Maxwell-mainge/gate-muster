package com.gatemuster.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatemuster.app.data.local.SettingsStore
import com.gatemuster.app.domain.repository.GateMusterRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URI

data class SettingsState(
    val url: String = "", val username: String = "", val password: String = "",
    val autoPunch: Boolean = true, val sound: Boolean = true,
    val urlError: String? = null, val userError: String? = null, val passError: String? = null,
    val loading: Boolean = false, val message: String? = null, val success: Boolean = false
)

class SettingsViewModel(
    private val store: SettingsStore,
    private val repository: GateMusterRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val s = store.load()
            _state.update { it.copy(url = s.url, username = s.username, password = s.password,
                autoPunch = s.autoPunch, sound = s.sound) }
        }
    }

    fun onUrl(v: String) = _state.update { it.copy(url = v, urlError = null, message = null) }
    fun onUser(v: String) = _state.update { it.copy(username = v, userError = null, message = null) }
    fun onPass(v: String) = _state.update { it.copy(password = v, passError = null, message = null) }

    fun onAutoPunch(on: Boolean) {
        _state.update { it.copy(autoPunch = on) }
        viewModelScope.launch { store.setAutoPunch(on) }
    }

    fun onSound(on: Boolean) {
        _state.update { it.copy(sound = on) }
        viewModelScope.launch { store.setSound(on) }
    }

    fun save(onDone: () -> Unit) {
        val s = _state.value
        if (s.loading) return
        val url = s.url.trim()
        val uri = runCatching { URI(url) }.getOrNull()
        val checked = s.copy(
            urlError = if (uri?.scheme.equals("https", true) && !uri?.host.isNullOrBlank()) null
                else "Enter an HTTPS address, e.g. https://example.com",
            userError = if (s.username.isBlank()) "Username is required" else null,
            passError = if (s.password.isEmpty()) "Password is required" else null,
            message = null
        )
        _state.value = checked
        if (listOf(checked.urlError, checked.userError, checked.passError).any { it != null }) return

        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            val error = repository.login(url, s.username.trim(), s.password)
            if (error == null) {
                store.saveConnection(url, s.username.trim(), s.password)
                _state.update { it.copy(success = true, message = "Simulated connection successful") }
                delay(900)
                onDone()
                _state.update { it.copy(loading = false, message = null) }
            } else {
                _state.update { it.copy(loading = false, success = false, message = error) }
            }
        }
    }
}
