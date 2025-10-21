package com.example.looprex.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.looprex.data.local.database.AppDatabase
import com.example.looprex.data.repository.CategoryRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.ui.screens.*
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import com.example.looprex.ui.viewmodel.product.ProductViewModel
import com.example.looprex.ui.viewmodel.product.ProductViewModelFactory

@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    // Obtener instancias de los repositorios para ProductViewModel
    val context = LocalContext.current.applicationContext
    val db = AppDatabase.getInstance(context)

    val productRepository = ProductRepository(db.productDao())
    val categoryRepository = CategoryRepository(db.categoryDao())

    val productViewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(productRepository, categoryRepository)
    )

    NavHost(
        navController = navController,
        startDestination = Routes.Splash.path,
        modifier = Modifier
    ) {
        // Splash
        composable(Routes.Splash.path) {
            Splash(navController = navController)
        }

        // Auth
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

        // Home (con productos dinámicos)
        composable(Routes.Home.path) {
            HomeScreen(
                navController = navController,
                productViewModel = productViewModel
            )
        }

        // TODO: Agregar más rutas aquí
    }
}

