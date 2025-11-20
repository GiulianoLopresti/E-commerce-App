package com.example.looprex.ui.screens.personal

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.looprex.storage.SessionManager
import com.example.looprex.navigation.Routes
import com.example.looprex.ui.components.navigation.AppBottomBar
import com.example.looprex.ui.components.profile.ProfileMenuItem
import com.example.looprex.ui.components.state.LoadingState
import com.example.looprex.ui.viewmodel.profile.ProfileViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel,
    sessionManager: SessionManager,
    userId: Long,
    onNavigateToAdmin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estado para la foto
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    // Launcher para la cámara
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCaptureUri != null) {
            photoUri = pendingCaptureUri
            viewModel.updateProfilePhoto(userId, pendingCaptureUri.toString())
        }
        pendingCaptureUri = null
    }

    LaunchedEffect(userId) {
        viewModel.loadUserData(userId)
    }

    LaunchedEffect(uiState.logoutRequested) {
        if (uiState.logoutRequested) {
            sessionManager.clearSession()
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
                    if (route != Routes.Profile.path) {
                        navController.navigate(route) {
                            popUpTo("home") {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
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
                // Avatar con foto de perfil
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                        .clickable {
                            // Crear archivo temporal para la foto
                            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                            val storageDir = File(context.cacheDir, "images").apply {
                                if (!exists()) mkdirs()
                            }
                            val photoFile = File(storageDir, "PROFILE_$timeStamp.jpg")
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                photoFile
                            )
                            pendingCaptureUri = uri
                            takePictureLauncher.launch(uri)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.user?.profilePhoto != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(Uri.parse(uiState.user!!.profilePhoto))
                                .crossfade(true)
                                .build(),
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(60.dp)
                        )
                    }

                    // Ícono de cámara superpuesto
                    Box(
                        modifier = Modifier
                            .offset(x = (-8).dp, y = (-8).dp)
                            .align(Alignment.BottomEnd)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Cambiar foto",
                            tint = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "${uiState.user?.name ?: ""} ${uiState.user?.lastname ?: ""}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Log.d("ProfileScreen", "Usuario: ${uiState.user?.name}")
                    Log.d("ProfileScreen", "Role: ${uiState.user?.role}")
                    Log.d("ProfileScreen", "Role name: ${uiState.user?.role?.name}")

                    if (uiState.user?.role?.name == "ADMIN") {
                        ProfileMenuItem(
                            icon = Icons.Default.AdminPanelSettings,
                            title = "Administración",
                            onClick = onNavigateToAdmin
                        )
                    }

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
                            containerColor = MaterialTheme.colorScheme.background,
                            modifier = Modifier,
                            onDismissRequest = { showLogoutDialog = false },
                            title = {
                                Text(
                                    color = MaterialTheme.colorScheme.secondary,
                                    text = "Cerrar sesión",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            text = {
                                Text(
                                    color = MaterialTheme.colorScheme.primary,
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