package com.gatemuster.app.domain.model

import java.time.LocalDate

data class Employee(val name: String, val nationalId: String)

data class Assignment(
    val id: Int, val requisitionId: Int, val department: String, val designation: String,
    val start: LocalDate, val end: LocalDate
)

enum class PunchState { READY_FOR_CLOCK_IN, READY_FOR_CLOCK_OUT, SHIFT_COMPLETED }

sealed interface LookupResult {
    data class Found(
        val employee: Employee, val assignment: Assignment, val state: PunchState,
        val allowedAction: String?, val actionLabel: String?, val targetDate: LocalDate,
        val overnight: Boolean = false, val timeIn: String? = null, val timeOut: String? = null,
        val message: String
    ) : LookupResult

    data class Failed(val code: String, val message: String) : LookupResult
}

sealed interface PunchResult {
    data class Success(
        val employee: Employee, val assignment: Assignment, val actionLabel: String,
        val workDate: LocalDate, val punchTime: String, val overnight: Boolean
    ) : PunchResult

    data class Failed(val code: String, val message: String) : PunchResult

    /** The server may or may not have recorded the punch. */
    data object ConnectionLost : PunchResult
}
