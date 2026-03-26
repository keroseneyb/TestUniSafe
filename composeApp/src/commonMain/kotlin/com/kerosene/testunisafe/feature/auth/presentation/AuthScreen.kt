package com.kerosene.testunisafe.feature.auth.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kerosene.testunisafe.designsystem.ui.AppDimens
import com.kerosene.testunisafe.designsystem.ui.AppErrorBlock
import com.kerosene.testunisafe.designsystem.ui.AppText
import com.kerosene.testunisafe.designsystem.ui.AppVerticalSpacer
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import testunisafe.composeapp.generated.resources.Res
import testunisafe.composeapp.generated.resources.authBtnAuthenticate
import testunisafe.composeapp.generated.resources.authBtnRegister
import testunisafe.composeapp.generated.resources.authCodePlaceholder
import testunisafe.composeapp.generated.resources.authStatusInitial
import testunisafe.composeapp.generated.resources.authTitle

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collectLatest {
            onAuthSuccess()
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { resource ->
            val message = getString(resource)
            snackbarHostState.showSnackbar(message)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(AppDimens.medium)
                )
            }
        }
    ) { paddingValues ->
        AuthContent(
            state = state,
            modifier = Modifier.padding(paddingValues),
            onRegisterClick = { viewModel.onRegister() },
            onAuthenticateClick = { viewModel.onAuthenticate() },
            onCodeChange = { viewModel.onInputCodeChange(it) }
        )
    }
}

@Composable
private fun AuthContent(
    state: AuthUiState,
    modifier: Modifier = Modifier,
    onRegisterClick: () -> Unit,
    onAuthenticateClick: () -> Unit,
    onCodeChange: (String) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(AppDimens.large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppText(
            resource = Res.string.authTitle,
            style = MaterialTheme.typography.headlineMedium
        )

        AppVerticalSpacer(AppDimens.huge)

        OutlinedTextField(
            value = state.inputCode,
            onValueChange = onCodeChange,
            modifier = Modifier.fillMaxWidth(0.8f),
            label = { AppText(Res.string.authCodePlaceholder) },
            singleLine = true,
            enabled = !state.isLoading
        )

        AppVerticalSpacer(AppDimens.large)

        AuthButtons(
            isLoading = state.isLoading,
            isAuthEnabled = state.isKeyAvailable,
            onRegisterClick = onRegisterClick,
            onAuthenticateClick = onAuthenticateClick
        )

        AppVerticalSpacer(AppDimens.extraLarge)

        StatusSection(state, onRetryRegister = onRegisterClick)
    }
}

@Composable
private fun AuthButtons(
    isLoading: Boolean,
    isAuthEnabled: Boolean,
    onRegisterClick: () -> Unit,
    onAuthenticateClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onRegisterClick,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            AppText(Res.string.authBtnRegister)
        }

        AppVerticalSpacer(AppDimens.medium)

        Button(
            onClick = onAuthenticateClick,
            enabled = isAuthEnabled,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            AppText(Res.string.authBtnAuthenticate)
        }
    }
}

@Composable
private fun StatusSection(
    state: AuthUiState,
    onRetryRegister: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when {
            state.isLoading -> CircularProgressIndicator()
            state.errorMessage != null -> ErrorSection(state.errorMessage, onRetryRegister)
            state.registrationCode == null -> InitialSection()
        }
    }
}

@Composable
private fun ErrorSection(message: String, onRetry: () -> Unit) {
    AppErrorBlock(message = message, onRetry = onRetry)
}

@Composable
private fun InitialSection() {
    AppText(
        resource = Res.string.authStatusInitial,
        style = MaterialTheme.typography.bodySmall
    )
}
