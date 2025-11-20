package com.example.looprex.ui.screens.personal

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.inputs.DropdownField
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.components.state.LoadingState
import com.example.looprex.ui.viewmodel.address.AddressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressScreen(
    navController: NavHostController,
    viewModel: AddressViewModel,
    userId: Long
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            viewModel.useCurrentLocation(context)
        }
    }

    LaunchedEffect(userId) {
        viewModel.loadAddressData(userId)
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
                        text = "Dirección",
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
                LoadingState(message = "Cargando dirección...")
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

                OutlinedButton(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    enabled = !uiState.isLoadingLocation,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isLoadingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Obteniendo ubicación...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Usar mi ubicación actual")
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Calle
                EditableField(
                    label = "Calle",
                    value = uiState.street,
                    onValueChange = viewModel::onStreetChange,
                    isError = uiState.streetError != null,
                    errorText = uiState.streetError
                )

                // Número
                EditableField(
                    label = "Número",
                    value = uiState.number,
                    onValueChange = viewModel::onNumberChange,
                    isError = uiState.numberError != null,
                    errorText = uiState.numberError
                )

                // Región (Dropdown)
                DropdownField(
                    label = "Región",
                    selectedItem = uiState.regions.find { it.regionId == uiState.selectedRegionId },
                    items = uiState.regions,
                    onItemSelected = { region -> viewModel.onRegionSelected(region.regionId!!) },  // Agregar !!
                    itemLabel = { it.name },
                    isError = uiState.regionError != null,
                    errorText = uiState.regionError
                )

                // Comuna (Dropdown)
                DropdownField(
                    label = "Comuna",
                    selectedItem = uiState.comunas.find { it.comunaId == uiState.selectedComunaId },
                    items = uiState.comunas,
                    onItemSelected = { comuna -> viewModel.onComunaSelected(comuna.comunaId!!) },  // Agregar !!
                    itemLabel = { it.name },
                    isError = uiState.comunaError != null,
                    errorText = uiState.comunaError,
                    enabled = uiState.selectedRegionId != null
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
                    onClick = { viewModel.submitAddress(userId) },
                    enabled = uiState.canSubmit,
                    isLoading = uiState.isSubmitting
                )
            }
        }
    }
}