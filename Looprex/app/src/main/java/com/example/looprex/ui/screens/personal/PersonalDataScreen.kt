package com.example.looprex.ui.screens.personal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.components.state.LoadingState
import com.example.looprex.ui.viewmodel.personalData.PersonalDataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalDataScreen(
    navController: NavHostController,
    viewModel: PersonalDataViewModel,
    userId: Long
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.loadUserData(userId)
    }

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            viewModel.clearSuccess()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Datos personales",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // RUT
                EditableField(
                    label = "RUT",
                    value = uiState.rut,
                    onValueChange = viewModel::onRutChange,
                    isError = uiState.rutError != null,
                    errorText = uiState.rutError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                // Nombre
                EditableField(
                    label = "Nombre",
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    isError = uiState.nameError != null,
                    errorText = uiState.nameError
                )

                // Apellido
                EditableField(
                    label = "Apellido",
                    value = uiState.lastName,
                    onValueChange = viewModel::onLastNameChange,
                    isError = uiState.lastNameError != null,
                    errorText = uiState.lastNameError
                )

                // Teléfono
                EditableField(
                    label = "Teléfono",
                    value = uiState.phone,
                    onValueChange = viewModel::onPhoneChange,
                    isError = uiState.phoneError != null,
                    errorText = uiState.phoneError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Mensaje de error
                if (uiState.errorMsg != null) {
                    Text(
                        text = uiState.errorMsg!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Botón Confirmar
                MainButton(
                    text = "Confirmar",
                    onClick = { viewModel.submitPersonalData(userId) },
                    enabled = uiState.canSubmit,
                    isLoading = uiState.isSubmitting
                )
            }
        }
    }
}
//cerrar sesion