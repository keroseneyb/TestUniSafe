package com.kerosene.testunisafe.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kerosene.testunisafe.navigation.AppNavGraph
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppScreen(
    viewModel: MainViewModel = koinViewModel()
) {
    val authStatus by viewModel.authStatus.collectAsStateWithLifecycle()

    AppNavGraph(authStatus = authStatus)
}