package com.gatemuster.app.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gatemuster.app.domain.model.LookupResult
import com.gatemuster.app.domain.model.PunchResult
import com.gatemuster.app.domain.model.PunchState
import com.gatemuster.app.presentation.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val titles = mapOf(
    "INVALID_INPUT" to "Enter a valid National ID", "NOT_FOUND" to "Casual not found",
    "INACTIVE" to "Account suspended or inactive", "NOT_SCHEDULED" to "Not scheduled for today",
    "REPLACED" to "Replaced mid-requisition", "REQUISITION_NOT_APPROVED" to "Requisition not approved",
    "DOUBLE_TAP" to "Double punch rejected", "NO_CLOCK_IN" to "No check-in found",
    "ID_MISMATCH" to "ID does not match assignment", "INVALID_ACTION" to "Access denied",
    "PERMISSION_DENIED" to "No gate muster access", "NETWORK" to "Network error", "UNCONFIRMED" to "Punch not confirmed"
)
private val noAdvice = setOf("INVALID_INPUT", "INVALID_ACTION", "PERMISSION_DENIED", "NETWORK", "UNCONFIRMED")

private fun LocalDate.pretty() = format(DateTimeFormatter.ofPattern("d MMM yyyy"))

@Composable
fun ResultCard(result: LookupResult) {
    val accent = when {
        result is LookupResult.Failed -> StatusBlocked
        (result as LookupResult.Found).state == PunchState.SHIFT_COMPLETED -> StatusCompleted
        else -> StatusSuccess
    }
    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.dp, accent)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (result) {
                is LookupResult.Failed -> {
                    Heading(titles[result.code] ?: "Access denied")
                    Text(result.message)
                    if (result.code !in noAdvice)
                        Text("Please refer to your supervisor or HR for assistance.")
                }
                is LookupResult.Found -> with(result) {
                    Heading(employee.name)
                    Text("National ID: ${employee.nationalId}")
                    Text("${assignment.designation}, ${assignment.department}")
                    Text("REQ-${assignment.requisitionId}")
                    Text("${assignment.start.pretty()} to ${assignment.end.pretty()}")
                    HorizontalDivider()
                    Text("Work date: ${targetDate.pretty()}" + if (overnight) " (Overnight)" else "")
                    timeIn?.let { Text("Time in: $it") }
                    timeOut?.let { Text("Time out: $it") }
                    Text(message, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SuccessCard(s: PunchResult.Success) = Card(
    Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(2.dp, StatusSuccess)
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("\u2713 ${s.actionLabel} at ${s.punchTime}", color = StatusSuccess,
            style = MaterialTheme.typography.titleLarge)
        Heading(s.employee.name)
        Text("National ID: ${s.employee.nationalId}")
        Text("${s.assignment.designation}, ${s.assignment.department}")
        Text("REQ-${s.assignment.requisitionId}")
        Text("${s.assignment.start.pretty()} to ${s.assignment.end.pretty()}")
        Text("Work date: ${s.workDate.pretty()}" + if (s.overnight) " (Overnight)" else "")
    }
}

@Composable
private fun Heading(text: String) = Text(text, style = MaterialTheme.typography.titleLarge)
