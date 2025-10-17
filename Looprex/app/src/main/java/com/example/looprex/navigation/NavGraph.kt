package com.example.looprex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.Splash.path // La app SIEMPRE empieza en el Splash.
    ) {
        // --- PANTALLA INDIVIDUAL: SPLASH ---
        // Esta es una pantalla simple que solo navega. No pertenece a ningún flujo.
        composable(Routes.Splash.path) {
            Splash(
                navController = navController,
                // Cuando tengas el ViewModel, lo usarás para decidir a dónde ir:
                // onNavigateToLogin = { navController.navigate(Routes.Login.path) },
                // onNavigateToHome = { navController.navigate(Routes.Home.path) }
            )
        }

        // --- GRÁFICO DE NAVEGACIÓN 1: AUTENTICACIÓN ---
        // Este es un "sub-gráfico" que agrupa todas las pantallas de login/registro.
        navigation(
            startDestination = Routes.Login.path, // La primera pantalla de este flujo es Login.
            route = "auth_graph" // Le damos un nombre a este grupo de rutas.
        ) {
            composable(Routes.Login.path) {
                // Aquí va tu pantalla de Login.
                // Esta pantalla usará el AuthViewModel para intentar iniciar sesión.
                LoginScreen(
                    onLoginSuccess = {
                        // Si el login es exitoso, navegas al gráfico principal
                        // y limpias el historial para que no pueda volver.
                        navController.navigate("main_graph") {
                            popUpTo("auth_graph") { inclusive = true }
                        }
                    },
                    // onNavigateToRegister = { navController.navigate(Routes.Register.path) }
                )
            }

            // composable(Routes.Register.path) {
            //     RegisterScreen(...)
            // }
        }

        // --- GRÁFICO DE NAVEGACIÓN 2: PRINCIPAL (DENTRO DE LA APP) ---
        // Este es el otro "sub-gráfico" que contiene todo lo que ve un usuario logueado.
        navigation(
            startDestination = Routes.Home.path, // La primera pantalla es Home.
            route = "main_graph" // Nombre del grupo.
        ) {
            composable(Routes.Home.path) {
                // Aquí va tu pantalla principal.
                // Esta pantalla probablemente tendrá un Scaffold con BottomBar y/o Drawer.
                HomeScreen(
                    // onNavigateToProfile = { navController.navigate(Routes.Profile.path) }
                )
            }
            // composable(Routes.Profile.path) { ... }
            // composable(Routes.Cart.path) { ... }
        }
    }
}

