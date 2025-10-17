package com.example.looprex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph
import androidx.navigation.compose.rememberNavController
import com.example.looprex.ui.theme.LooprexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            LooprexTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
fun AppRoot(authViewModel: AuthViewModel) {
    // 1. Crea y recuerda el NavController.
    val navController = rememberNavController()

    // 2. DECISIÓN CLAVE: Determina la ruta de inicio.
    // Consulta al ViewModel para saber si el usuario ya está autenticado.
    val startDestination = if (authViewModel.isUserLoggedIn.value) {
        "main_graph" // Si está logueado, vamos directo al Home.
    } else {
        "auth_graph" // Si no, vamos al Login.
    }

    // 3. Lanza el NavGraph, pasándole el NavController y la ruta de inicio decidida.
    NavGraph(
        navController = navController,
        startDestination = startDestination
    )
}