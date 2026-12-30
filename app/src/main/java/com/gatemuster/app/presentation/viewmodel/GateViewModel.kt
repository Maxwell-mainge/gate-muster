package com.gatemuster.app.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gatemuster.app.domain.model.LookupResult
import com.gatemuster.app.domain.model.PunchResult
import com.gatemuster.app.domain.model.PunchState
import com.gatemuster.app.domain.repository.GateMusterRepository
import kotlinx.coroutines.launch

class GateViewModel(
    private val repository: GateMusterRepository,
    private val autoPunch: suspend () -> Boolean,
    private val unconfirmed: MutableSet<String>  // IDs whose last punch got no reply
) : ViewModel() {
    var field by mutableStateOf(TextFieldValue())
        private set
    var result by mutableStateOf<LookupResult?>(null)
        private set
    var success by mutableStateOf<PunchResult.Success?>(null)
        private set
    var punchError by mutableStateOf<LookupResult.Failed?>(null)
        private set
    var busy by mutableStateOf<String?>(null)  // status text while a request runs
        private set

    val canConfirm get() = busy == null && punchError == null &&
        (result as? LookupResult.Found)?.allowedAction != null

    fun onInput(value: TextFieldValue) {
        if (busy != null) return
        val clean = value.copy(text = value.text.uppercase().filter { it.isLetterOrDigit() })
        if (clean.text != field.text) reset()
        field = clean
    }

    fun onScanned(code: String) {
        if (busy != null) return
        val id = code.trim()
        // Never strip characters out of a foreign code to manufacture an ID
        if (id.length > 20 || id.isEmpty() || !id.all { it.isLetterOrDigit() }) {
            clear()
            result = LookupResult.Failed("INVALID_INPUT", "This code is not a National ID.")
            return
        }
        onInput(TextFieldValue(id))
        search()
    }

    fun clear() {
        field = TextFieldValue()
        reset()
    }

    private fun reset() {
        result = null
        success = null
        punchError = null
    }

    private fun selectId() {
        field = field.copy(selection = TextRange(0, field.text.length))
    }

    fun search() {
        if (busy != null) return
        reset()
        busy = "Looking up employee"
        val id = field.text
        viewModelScope.launch {
            val response = if (id.isEmpty())
                LookupResult.Failed("INVALID_INPUT", "Type or scan a National ID.")
            else repository.lookup(id)
            result = response
            val found = response as? LookupResult.Found
            if (found?.state == PunchState.SHIFT_COMPLETED) unconfirmed -= id
            if (found?.allowedAction == null) {
                selectId()
                busy = null
            } else if (autoPunch() && id !in unconfirmed) {
                record(found)
            } else busy = null
        }
    }

    fun confirm() {
        val found = result as? LookupResult.Found ?: return
        if (!canConfirm) return
        busy = "Processing confirmation"
        viewModelScope.launch { record(found) }
    }

    private suspend fun record(found: LookupResult.Found) {
        val action = found.allowedAction ?: return
        val id = found.employee.nationalId
        busy = if (action == "IN") "Recording check-in" else "Recording check-out"
        when (val reply = repository.punch(found.assignment.id, action, id)) {
            is PunchResult.Success -> {
                unconfirmed -= id
                clear()
                success = reply
            }
            is PunchResult.Failed -> {
                punchError = LookupResult.Failed(reply.code, reply.message)
                selectId()
            }
            PunchResult.ConnectionLost -> {
                unconfirmed += id
                punchError = LookupResult.Failed(
                    "UNCONFIRMED", "Punch not confirmed. Look up this ID again."
                )
                selectId()
            }
        }
        busy = null
    }
}
