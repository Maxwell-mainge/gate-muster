package com.gatemuster.app.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatemuster.app.domain.model.LookupResult
import com.gatemuster.app.domain.model.PunchState
import com.gatemuster.app.domain.repository.GateMusterRepository
import kotlinx.coroutines.launch

class GateViewModel(private val repository: GateMusterRepository) : ViewModel() {
    var field by mutableStateOf(TextFieldValue())
        private set
    var result by mutableStateOf<LookupResult?>(null)
        private set
    var loading by mutableStateOf(false)
        private set

    fun onInput(value: TextFieldValue) {
        if (loading) return
        val clean = value.copy(text = value.text.uppercase().filter { it.isLetterOrDigit() })
        if (clean.text != field.text) result = null  // never show a card for a different ID
        field = clean
    }

    fun clear() {
        field = TextFieldValue()
        result = null
    }

    fun search() {
        if (loading) return
        loading = true
        result = null
        val id = field.text
        viewModelScope.launch {
            val response = if (id.isEmpty())
                LookupResult.Failed("INVALID_INPUT", "Type or scan a National ID.")
            else repository.lookup(id)
            result = response
            // Errors and completed shifts keep the ID selected, so the next entry replaces it
            if (response is LookupResult.Failed ||
                (response as LookupResult.Found).state == PunchState.SHIFT_COMPLETED
            ) field = field.copy(selection = TextRange(0, field.text.length))
            loading = false
        }
    }
}
