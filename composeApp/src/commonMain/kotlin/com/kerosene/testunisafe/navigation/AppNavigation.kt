package com.kerosene.testunisafe.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.kerosene.testunisafe.feature.auth.presentation.AuthScreen
import com.kerosene.testunisafe.feature.shopping.presentation.ShoppingScreen
import com.kerosene.testunisafe.feature.shopping.presentation.ShoppingViewModel
import com.kerosene.testunisafe.feature.splash.SplashScreen
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.splashScreen() {
    composable<Splash> {
        SplashScreen()
    }
}

fun NavGraphBuilder.loginScreen(onAuthSuccess: () -> Unit) {
    composable<Login> {
        AuthScreen(onAuthSuccess = onAuthSuccess)
    }
}

fun NavGraphBuilder.shoppingScreen() {
    composable<Shopping> {
        val viewModel: ShoppingViewModel = koinViewModel()
        ShoppingScreen(viewModel = viewModel)
    }
}
