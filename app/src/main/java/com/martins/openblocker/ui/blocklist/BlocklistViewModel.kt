package com.martins.openblocker.ui.blocklist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.martins.openblocker.OpenBlockerApp
import com.martins.openblocker.data.repository.BlockListRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BlocklistViewModel(private val repo: BlockListRepository) : ViewModel() {

    val sites = repo.sites
        .map { list -> list.map { it.domain } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var hasError by mutableStateOf(false)
        private set

    fun add(input: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (repo.add(input)) {
                hasError = false
                onSuccess()
            } else {
                hasError = true
            }
        }
    }

    fun remove(domain: String) {
        viewModelScope.launch { repo.remove(domain) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OpenBlockerApp
                BlocklistViewModel(app.repository)
            }
        }
    }
}