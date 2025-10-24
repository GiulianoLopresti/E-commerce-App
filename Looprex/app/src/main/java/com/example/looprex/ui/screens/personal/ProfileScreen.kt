package com.example.looprex.ui.screens.personal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.navigation.Routes
import com.example.looprex.ui.components.navigation.AppBottomBar
import com.example.looprex.ui.components.profile.ProfileMenuItem
import com.example.looprex.ui.components.state.LoadingState
import com.example.looprex.ui.viewmodel.profile.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel,
    userId: Long
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadUserData(userId)
    }

    // Manejar logout
    LaunchedEffect(uiState.logoutRequested) {
        if (uiState.logoutRequested) {
            viewModel.clearLogoutRequest()
            navController.navigate(Routes.Login.path) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Mi cuenta",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            AppBottomBar(
                currentRoute = Routes.Profile.path,
                onNavItemClick = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                LoadingState(message = "Cargando perfil...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Avatar y nombre
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        tint = MaterialTheme.colorScheme.background,
                        modifier = Modifier.size(50.dp)
                    )
                }

                Text(
                    text = "${uiState.user?.name ?: ""} ${uiState.user?.lastName ?: ""}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Opciones del menú
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileMenuItem(
                        icon = Icons.Default.Person,
                        title = "Datos personales",
                        onClick = { navController.navigate(Routes.PersonalData.path) }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.LocationOn,
                        title = "Dirección",
                        onClick = { navController.navigate(Routes.Address.path) }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.Lock,
                        title = "Seguridad",
                        onClick = { navController.navigate(Routes.Security.path) }
                    )

                    ProfileMenuItem(
                        icon = Icons.Default.ShoppingBag,
                        title = "Mis pedidos",
                        onClick = { navController.navigate(Routes.Orders.path) }
                    )

                    // Botón de cerrar sesión
                    var showLogoutDialog by remember { mutableStateOf(false) }

                    ProfileMenuItem(
                        icon = Icons.Default.Output,
                        title = "Cerrar sesión",
                        onClick = { showLogoutDialog = true },
                        showArrow = false
                    )

                    // Diálogo de confirmación
                    if (showLogoutDialog) {
                        AlertDialog(
                            onDismissRequest = { showLogoutDialog = false },
                            title = {
                                Text(
                                    text = "Cerrar sesión",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            text = {
                                Text(
                                    text = "¿Estás seguro de que quieres cerrar sesión?",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showLogoutDialog = false
                                        viewModel.logout()
                                    }
                                ) {
                                    Text(
                                        "Sí, cerrar sesión",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showLogoutDialog = false }) {
                                    Text("Cancelar")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}