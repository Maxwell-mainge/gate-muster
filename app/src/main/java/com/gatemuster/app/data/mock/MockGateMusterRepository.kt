package com.gatemuster.app.data.mock

import com.gatemuster.app.domain.model.LookupResult
import com.gatemuster.app.domain.model.PunchResult
import com.gatemuster.app.domain.model.PunchState
import com.gatemuster.app.domain.repository.GateMusterRepository
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Simulated server. State lasts until the app process ends. */
class MockGateMusterRepository : GateMusterRepository {
    private val changed = mutableMapOf<String, LookupResult.Found>()

    private fun current(id: String) = changed[id] ?: mockLookup(id)

    override suspend fun lookup(nationalId: String): LookupResult {
        delay(700)
        return current(nationalId)
    }

    override suspend fun punch(assignmentId: Int, action: String, nationalId: String): PunchResult {
        delay(900)
        val now = current(nationalId) as? LookupResult.Found
        if (now == null || now.assignment.id != assignmentId)
            return PunchResult.Failed("ID_MISMATCH", "ID does not match this assignment.")
        if (nationalId == "DEMO010" || now.allowedAction != action)
            return PunchResult.Failed("DOUBLE_TAP", "This punch was already recorded.")
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        val goingIn = action == "IN"
        changed[nationalId] = now.copy(
            state = if (goingIn) PunchState.READY_FOR_CLOCK_OUT else PunchState.SHIFT_COMPLETED,
            allowedAction = if (goingIn) "OUT" else null,
            actionLabel = if (goingIn) "Clock Out" else null,
            timeIn = if (goingIn) time.take(5) else now.timeIn,
            timeOut = if (goingIn) null else time.take(5),
            message = if (goingIn) "Ready to punch."
                else "Shift completed. No further punch is allowed for this work date."
        )
        // Recorded above, but the reply never arrives
        if (nationalId == "DEMO009") return PunchResult.ConnectionLost
        return PunchResult.Success(
            now.employee, now.assignment, if (goingIn) "Clocked In" else "Clocked Out",
            now.targetDate, time, now.overnight
        )
    }

    override suspend fun login(url: String, username: String, password: String): String? {
        delay(1200)
        return when (password) {
            "demo1234" -> null
            "nopermission" -> "This account has no gate muster permission."
            "offline" -> "Network error. Check your connection."
            else -> "Invalid username or password. (Simulated: use demo1234.)"
        }
    }
}
