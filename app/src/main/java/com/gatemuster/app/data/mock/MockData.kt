package com.gatemuster.app.data.mock

import com.gatemuster.app.domain.model.*
import com.gatemuster.app.domain.model.LookupResult.Failed
import com.gatemuster.app.domain.model.LookupResult.Found
import java.time.LocalDate

/** Fictional demonstration records only. */
fun mockLookup(id: String): LookupResult {
    val today = LocalDate.now()
    fun found(n: Int, name: String, state: PunchState, date: LocalDate = today) = Found(
        Employee(name, id),
        Assignment(300 + n, 60 + n, "Stores", "Loader", today.minusDays(2), today.plusDays(4)),
        state,
        allowedAction = when (state) {
            PunchState.READY_FOR_CLOCK_IN -> "IN"
            PunchState.READY_FOR_CLOCK_OUT -> "OUT"
            PunchState.SHIFT_COMPLETED -> null
        },
        actionLabel = when (state) {
            PunchState.READY_FOR_CLOCK_IN -> "Clock In"
            PunchState.READY_FOR_CLOCK_OUT -> "Clock Out"
            PunchState.SHIFT_COMPLETED -> null
        },
        targetDate = date,
        overnight = date != today,
        timeIn = if (state == PunchState.READY_FOR_CLOCK_IN) null else "08:02",
        timeOut = if (state == PunchState.SHIFT_COMPLETED) "17:05" else null,
        message = if (state == PunchState.SHIFT_COMPLETED)
            "Shift completed. No further punch is allowed for this work date."
        else "Ready to punch."
    )
    return when (id) {
        "DEMO001" -> found(1, "Jane Doe", PunchState.READY_FOR_CLOCK_IN)
        "DEMO002" -> found(2, "John Kamau", PunchState.READY_FOR_CLOCK_OUT, today.minusDays(1))
        "DEMO003" -> found(3, "Mary Wanjiku", PunchState.SHIFT_COMPLETED)
        "DEMO004" -> Failed("NOT_SCHEDULED", "Peter Mwangi has no assignment today.")
        "DEMO005" -> Failed("INACTIVE", "Grace Njeri's account is inactive.")
        "DEMO007" -> Failed("REPLACED", "This casual was replaced on the requisition.")
        "DEMO008" -> Failed("REQUISITION_NOT_APPROVED", "The requisition is awaiting approval.")
        "DEMO009" -> found(9, "Amina Hassan", PunchState.READY_FOR_CLOCK_IN)
        "DEMO010" -> found(10, "Brian Kiptoo", PunchState.READY_FOR_CLOCK_IN)
        "OFFLINE" -> Failed("NETWORK", "Could not reach the server.")
        "NOPERM" -> Failed("PERMISSION_DENIED", "This account cannot mark gate muster.")
        else -> Failed("NOT_FOUND", "No casual matches this National ID.")
    }
}
