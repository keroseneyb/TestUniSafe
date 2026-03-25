package com.kerosene.testunisafe.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kerosene.testunisafe.data.local.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MainViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    val authStatus: StateFlow<AuthStatus> = sessionManager.authKey
        .map { key ->
            if (key == null) AuthStatus.Unauthorized else AuthStatus.Authorized
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AuthStatus.Loading
        )
}
