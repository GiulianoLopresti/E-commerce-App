package com.example.looprex.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.looprex.ui.screens.*
import com.example.looprex.ui.viewmodel.auth.AuthViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Splash.path,
        modifier = Modifier
    ) {
        //splash
        composable(Routes.Splash.path) {
            Splash(navController = navController)
        }

        //auth
        composable(Routes.Login.path) {
            LoginScreen(
                vm = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.Home.path) {
                        popUpTo(Routes.Login.path) {
                            inclusive = true
                        }
                    }
                },
                onGoRegister = {
                    navController.navigate(Routes.Register.path)
                }
            )
        }
        composable(Routes.Register.path) {
            RegisterScreen(
                vm = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.Login.path) {
                        popUpTo(Routes.Register.path) {
                            inclusive = true
                        }
                    }
                },
                onGoLogin = {
                    navController.navigate(Routes.Login.path)
                }
            )
        }
        //otros
    }
}

