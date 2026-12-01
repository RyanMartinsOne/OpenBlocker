package com.martins.openblocker.security

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.martins.openblocker.OpenBlockerApp
import com.martins.openblocker.data.prefs.SettingsDataStore
import kotlinx.coroutines.flow.first

class AppLockViewModel(private val store: SettingsDataStore) : ViewModel() {

    var unlocked by mutableStateOf(false)
        private set

    fun lock() { unlocked = false }
    fun unlock() { unlocked = true }

    suspend fun isLockEnabled(): Boolean = store.biometricLock.first()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OpenBlockerApp
                AppLockViewModel(app.settings)
            }
        }
    }
}