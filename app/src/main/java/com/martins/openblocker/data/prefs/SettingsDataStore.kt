package com.martins.openblocker.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    private val redirectKey = stringPreferencesKey("redirect_url")

    val redirectUrl: Flow<String> =
        context.dataStore.data.map { it[redirectKey] ?: DEFAULT_URL }

    suspend fun setRedirectUrl(url: String) {
        context.dataStore.edit { it[redirectKey] = url }
    }

    private val lockKey = booleanPreferencesKey("biometric_lock")

    val biometricLock: Flow<Boolean> =
        context.dataStore.data.map { it[lockKey] ?: false }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[lockKey] = enabled }
    }

    companion object {
        const val DEFAULT_URL = "https://www.google.com"

        /** Retorna a URL completa ou null se for inválida. */
        fun normalizeUrl(input: String): String? {
            val text = input.trim()
            if (text.isEmpty() || text.contains(' ')) return null
            val url = if (text.startsWith("http://") || text.startsWith("https://")) text
            else "https://$text"
            val host = url.substringAfter("://").substringBefore("/")
            return if (host.contains('.')) url else null
        }
    }
}