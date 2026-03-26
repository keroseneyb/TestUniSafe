package com.kerosene.testunisafe.feature.auth.presentation

import org.jetbrains.compose.resources.StringResource

data class AuthUiState(
    val isLoading: Boolean = false,
    val registrationCode: String? = null,
    val inputCode: String = "",
    val errorMessage: String? = null,
    val snackbarMessage: StringResource? = null,
    val authKey: String? = null,
) {
    val isKeyAvailable: Boolean get() = (registrationCode != null || inputCode.isNotBlank()) && !isLoading
}
