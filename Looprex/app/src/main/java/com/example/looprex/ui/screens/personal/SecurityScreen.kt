package com.example.looprex.ui.screens.personal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.inputs.EmailField
import com.example.looprex.ui.components.common.inputs.PasswordField
import com.example.looprex.ui.components.state.LoadingState
import com.example.looprex.ui.viewmodel.security.SecurityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityScreen(
    navController: NavHostController,
    viewModel: SecurityViewModel,
    userId: Long
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadUserData(userId)
    }

    // Snackbar para mostrar éxito
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successPassword) {
        if (uiState.successPassword) {
            snackbarHostState.showSnackbar("Contraseña actualizada exitosamente")
            viewModel.clearSuccess()
        }
    }

    LaunchedEffect(uiState.successEmail) {
        if (uiState.successEmail) {
            snackbarHostState.showSnackbar("Email actualizado exitosamente")
            viewModel.clearSuccess()
        }
    }

    LaunchedEffect(uiState.errorMsg) {
        uiState.errorMsg?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Seguridad",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                LoadingState(message = "Cargando datos...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // ========== SECCIÓN: CAMBIAR CONTRASEÑA ==========
                Text(
                    text = "Cambiar contraseña",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PasswordField(
                        value = uiState.currentPassword,
                        onValueChange = viewModel::onCurrentPasswordChange,
                        label = "Contraseña actual",
                        isError = uiState.currentPasswordError != null,
                        errorText = uiState.currentPasswordError
                    )

                    PasswordField(
                        value = uiState.newPassword,
                        onValueChange = viewModel::onNewPasswordChange,
                        label = "Nueva contraseña",
                        isError = uiState.newPasswordError != null,
                        errorText = uiState.newPasswordError
                    )

                    PasswordField(
                        value = uiState.confirmNewPassword,
                        onValueChange = viewModel::onConfirmNewPasswordChange,
                        label = "Confirmar nueva contraseña",
                        isError = uiState.confirmNewPasswordError != null,
                        errorText = uiState.confirmNewPasswordError
                    )

                    MainButton(
                        text = "Cambiar contraseña",
                        onClick = { viewModel.submitPasswordChange(userId) },
                        enabled = uiState.canSubmitPassword,
                        isLoading = uiState.isSubmittingPassword
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                // ========== SECCIÓN: CAMBIAR EMAIL ==========
                Text(
                    text = "Cambiar correo electrónico",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Mostrar email actual
                    Text(
                        text = "Email actual: ${uiState.currentEmail}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondary
                    )

                    EmailField(
                        value = uiState.newEmail,
                        onValueChange = viewModel::onNewEmailChange,
                        isError = uiState.newEmailError != null,
                        errorText = uiState.newEmailError
                    )

                    PasswordField(
                        value = uiState.emailConfirmPassword,
                        onValueChange = viewModel::onEmailConfirmPasswordChange,
                        label = "Confirmar con contraseña",
                        isError = uiState.emailConfirmPasswordError != null,
                        errorText = uiState.emailConfirmPasswordError
                    )

                    MainButton(
                        text = "Cambiar correo",
                        onClick = { viewModel.submitEmailChange(userId) },
                        enabled = uiState.canSubmitEmail,
                        isLoading = uiState.isSubmittingEmail
                    )
                }

                // Mensaje de error general
                if (uiState.errorMsg != null) {
                    Text(
                        text = uiState.errorMsg!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

