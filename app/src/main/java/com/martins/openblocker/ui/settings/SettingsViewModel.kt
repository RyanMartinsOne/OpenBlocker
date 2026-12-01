package com.martins.openblocker.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.martins.openblocker.OpenBlockerApp
import com.martins.openblocker.data.prefs.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val store: SettingsDataStore) : ViewModel() {

    val savedUrl = store.redirectUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var hasError by mutableStateOf(false)
        private set

    val biometricLock = store.biometricLock
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch { store.setBiometricLock(enabled) }
    }

    fun save(input: String, onSuccess: (String) -> Unit) {
        val url = SettingsDataStore.normalizeUrl(input)
        if (url == null) {
            hasError = true
            return
        }
        hasError = false
        viewModelScope.launch {
            store.setRedirectUrl(url)
            onSuccess(url)
        }
    }

    fun reset(onDone: (String) -> Unit) {
        hasError = false
        viewModelScope.launch {
            store.setRedirectUrl(SettingsDataStore.DEFAULT_URL)
            onDone(SettingsDataStore.DEFAULT_URL)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OpenBlockerApp
                SettingsViewModel(app.settings)
            }
        }
    }
}