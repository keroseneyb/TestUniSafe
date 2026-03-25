package com.kerosene.testunisafe.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.kerosene.testunisafe.feature.splash.SplashScreen
import com.kerosene.testunisafe.main.AuthStatus

@Composable
fun AppNavGraph(
    authStatus: AuthStatus,
) {
    Crossfade(targetState = authStatus) { status ->
        when (status) {
            is AuthStatus.Loading -> {
                SplashScreen()
            }

            is AuthStatus.Authorized -> {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Shopping) {
                    shoppingScreen()
                }
            }

            is AuthStatus.Unauthorized -> {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Login) {
                    loginScreen( onAuthSuccess = {} )
                }
            }
        }
    }
}
