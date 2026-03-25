package com.kerosene.testunisafe.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kerosene.testunisafe.data.local.SessionManager
import com.kerosene.testunisafe.domain.usecase.GenerateRegistrationCodeUseCase
import com.kerosene.testunisafe.domain.usecase.GetAuthKeyUseCase
import com.kerosene.testunisafe.utils.toErrorMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.authRegistrationSuccess
import testunisafe.composeapp.generated.resources.authSuccessMessage

class AuthViewModel(
    private val getAuthKeyUseCase: GetAuthKeyUseCase,
    private val generateRegistrationCodeUseCase: GenerateRegistrationCodeUseCase,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            sessionManager.registrationCode.collectLatest { code ->
                _uiState.update { currentState ->
                    currentState.copy(
                        registrationCode = code,
                        inputCode = if (currentState.inputCode.isBlank() && code != null) code else currentState.inputCode
                    )
                }
            }
        }
    }

    fun onAuthenticate() {
        val key =
            _uiState.value.inputCode.takeIf { it.isNotBlank() } ?: _uiState.value.registrationCode
            ?: return
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            getAuthKeyUseCase(key).fold(
                onSuccess = { auth ->
                    val finalKey = auth.key
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            authKey = finalKey,
                            snackbarMessage = Res.string.authSuccessMessage
                        )
                    }
                    delay(1500)
                    sessionManager.saveRegistrationCode(key)
                    sessionManager.saveAuthKey(finalKey)
                    _navigationEvent.emit(finalKey)
                },
                onFailure = { exception ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = exception.toErrorMessage()
                        )
                    }
                }
            )
        }
    }

    fun onRegister() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            generateRegistrationCodeUseCase().fold(
                onSuccess = { response ->
                    val key = response.key
                    sessionManager.saveRegistrationCode(key)
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            inputCode = key,
                            snackbarMessage = Res.string.authRegistrationSuccess
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = exception.toErrorMessage()
                        )
                    }
                }
            )
        }
    }

    fun onInputCodeChange(code: String) {
        _uiState.update { it.copy(inputCode = code) }
    }

    fun resetSnackbarMessage() {
        _uiState.update { currentState -> currentState.copy(snackbarMessage = null) }
    }
}
