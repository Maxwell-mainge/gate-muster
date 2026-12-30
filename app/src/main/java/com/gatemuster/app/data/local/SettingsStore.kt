package com.gatemuster.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("settings")

data class AppSettings(
    val url: String, val username: String, val password: String,
    val autoPunch: Boolean, val sound: Boolean
) {
    val isConfigured get() = url.isNotBlank() && username.isNotBlank() && password.isNotEmpty()
}

class SettingsStore(private val context: Context, private val crypto: CryptoManager) {
    private val url = stringPreferencesKey("url")
    private val user = stringPreferencesKey("username")
    private val pass = stringPreferencesKey("password_encrypted")
    private val auto = booleanPreferencesKey("auto_punch")
    private val sound = booleanPreferencesKey("sound")

    suspend fun load(): AppSettings {
        val p = context.dataStore.data.first()
        return AppSettings(
            p[url] ?: "", p[user] ?: "", p[pass]?.let(crypto::decrypt) ?: "",
            p[auto] ?: true, p[sound] ?: true
        )
    }

    suspend fun saveConnection(newUrl: String, newUser: String, password: String) {
        context.dataStore.edit {
            it[url] = newUrl; it[user] = newUser; it[pass] = crypto.encrypt(password)
        }
    }

    suspend fun setAutoPunch(on: Boolean) { context.dataStore.edit { it[auto] = on } }
    suspend fun setSound(on: Boolean) { context.dataStore.edit { it[sound] = on } }
}
