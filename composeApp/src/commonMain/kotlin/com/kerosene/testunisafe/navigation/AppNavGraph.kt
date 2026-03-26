package com.kerosene.testunisafe.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.kerosene.testunisafe.main.AuthStatus

@Composable
fun AppNavGraph(
    authStatus: AuthStatus,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Splash
    ) {
        splashScreen()
        loginScreen(onAuthSuccess = {})
        shoppingScreen()
    }

    LaunchedEffect(authStatus) {
        when (authStatus) {
            is AuthStatus.Authorized -> {
                navController.navigate(Shopping) {
                    popUpTo(Splash) { inclusive = true }
                    popUpTo(Login) { inclusive = true }
                }
            }

            is AuthStatus.Unauthorized -> {
                navController.navigate(Login) {
                    popUpTo(Splash) { inclusive = true }
                    popUpTo(Shopping) { inclusive = true }
                }
            }

            is AuthStatus.Loading -> {}
        }
    }
}
