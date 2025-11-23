package com.example.looprex

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.looprex.storage.SessionManager
import com.example.looprex.ui.screens.HomeScreen
import com.example.looprex.ui.screens.auth.LoginScreen
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import com.example.looprex.ui.viewmodel.cart.CartViewModel
import com.example.looprex.ui.viewmodel.product.ProductViewModel

@Composable
fun TestNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    productViewModel: ProductViewModel,
    cartViewModel: CartViewModel,
    sessionManager: SessionManager,
    startDestination: String = "login"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier
    ) {
        composable("login") {
            LoginScreen(
                vm = authViewModel,
                sessionManager = sessionManager,
                onLoginSuccess = { userId ->
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onGoRegister = {
                }
            )
        }

        composable("home") {
            HomeScreen(
                navController = navController,
                productViewModel = productViewModel,
                cartViewModel = cartViewModel
            )
        }
    }
}