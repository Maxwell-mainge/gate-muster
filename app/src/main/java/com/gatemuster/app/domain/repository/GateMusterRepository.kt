package com.gatemuster.app.domain.repository

import com.gatemuster.app.domain.model.LookupResult

interface GateMusterRepository {
    suspend fun lookup(nationalId: String): LookupResult

    /** Returns null on success, otherwise a message for the user. */
    suspend fun login(url: String, username: String, password: String): String?
}
