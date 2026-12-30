package com.gatemuster.app.data.mock

import com.gatemuster.app.domain.model.LookupResult
import com.gatemuster.app.domain.repository.GateMusterRepository
import kotlinx.coroutines.delay

/** Simulated server. No network traffic is sent. */
class MockGateMusterRepository : GateMusterRepository {
    override suspend fun lookup(nationalId: String): LookupResult {
        delay(700)
        return mockLookup(nationalId)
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
