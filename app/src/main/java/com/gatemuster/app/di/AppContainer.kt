package com.gatemuster.app.di

import android.content.Context
import com.gatemuster.app.data.local.CryptoManager
import com.gatemuster.app.data.local.SettingsStore
import com.gatemuster.app.data.mock.MockGateMusterRepository
import com.gatemuster.app.domain.repository.GateMusterRepository

class AppContainer(context: Context) {
    val settings = SettingsStore(context.applicationContext, CryptoManager())
    val unconfirmed = mutableSetOf<String>()
    val repository: GateMusterRepository = MockGateMusterRepository()
}
