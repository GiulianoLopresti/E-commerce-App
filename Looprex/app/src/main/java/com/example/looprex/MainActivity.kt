package com.example.looprex

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.looprex.data.local.database.AppDatabase
import com.example.looprex.data.repository.UserRepository
import com.example.looprex.navigation.AppNavGraph
import com.example.looprex.storage.SessionManager
import com.example.looprex.ui.theme.LooprexTheme
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import com.example.looprex.ui.viewmodel.auth.AuthViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            val db = AppDatabase.getInstance(applicationContext)

            val userCount = db.userDao().getAll().size
            val productCount = db.productDao().getAll().size
            val categoryCount = db.categoryDao().getAll().size
            val regionCount = db.regionDao().getAll().size
            val comunaCount = db.comunaDao().getAll().size

            Log.d("DB_CHECK", "=== VERIFICACIÓN DE BASE DE DATOS ===")
            Log.d("DB_CHECK", "Usuarios: $userCount")
            Log.d("DB_CHECK", "Productos: $productCount")
            Log.d("DB_CHECK", "Categorías: $categoryCount")
            Log.d("DB_CHECK", "Regiones: $regionCount")
            Log.d("DB_CHECK", "Comunas: $comunaCount")
            Log.d("DB_CHECK", "====================================")

            if (userCount == 0) {
                Log.e("DB_CHECK", "⚠️ LA BASE DE DATOS ESTÁ VACÍA - NO SE CARGARON LOS DATOS")
            }
        }

        enableEdgeToEdge()
        setContent {
            LooprexTheme {
                Surface {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current.applicationContext

    // Dependencias
    val db = AppDatabase.getInstance(context)
    val userDao = db.userDao()
    val userRepository = UserRepository(userDao)
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(userRepository)
    )

    // SessionManager
    val sessionManager = SessionManager(context)
    val isLoggedIn by sessionManager.isLoggedIn.collectAsState(initial = false)
    val userId by sessionManager.userId.collectAsState(initial = null)

    val navController = rememberNavController()

    AppNavGraph(
        navController = navController,
        authViewModel = authViewModel,
        sessionManager = sessionManager,
        isLoggedIn = isLoggedIn,
        loggedUserId = userId
    )
}