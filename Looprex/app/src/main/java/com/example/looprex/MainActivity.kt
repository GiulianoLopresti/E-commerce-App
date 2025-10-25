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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.looprex.data.local.database.AppDatabase
import com.example.looprex.data.repository.UserRepository
import com.example.looprex.navigation.AppNavGraph
import com.example.looprex.storage.SessionManager
import com.example.looprex.ui.theme.LooprexTheme
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import com.example.looprex.ui.viewmodel.auth.AuthViewModelFactory


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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