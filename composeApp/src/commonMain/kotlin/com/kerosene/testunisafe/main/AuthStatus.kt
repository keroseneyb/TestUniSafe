package com.kerosene.testunisafe.main

sealed interface AuthStatus {
    data object Loading : AuthStatus
    data object Authorized : AuthStatus
    data object Unauthorized : AuthStatus
}