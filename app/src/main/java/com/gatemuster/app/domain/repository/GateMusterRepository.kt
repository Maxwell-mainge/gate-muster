package com.gatemuster.app.domain.repository

interface GateMusterRepository {
    /** Returns null on success, otherwise a message for the user. */
    suspend fun login(url: String, username: String, password: String): String?
}
