package com.example.looprex.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.data.local.model.region.RegionEntity
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import kotlinx.coroutines.launch

// ========== REGION EDIT SCREEN ==========
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionEditScreen(
    navController: NavHostController,
    viewModel: AdminViewModel,
    regionId: String
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isNew = regionId == "new"
    val region = if (!isNew) {
        uiState.regions.find { it.regionId == regionId.toLongOrNull() }
    } else null

    var name by remember { mutableStateOf(region?.name ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        nameError = if (name.isBlank()) "El nombre es obligatorio" else null
        return nameError == null
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isNew) "Nueva Región" else "Editar Región",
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
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EditableField(
                label = "Nombre de la Región",
                value = name,
                onValueChange = { name = it },
                isError = nameError != null,
                errorText = nameError
            )

            Spacer(modifier = Modifier.height(16.dp))

            MainButton(
                text = if (isNew) "Crear Región" else "Guardar Cambios",
                onClick = {
                    if (validate()) {
                        scope.launch {
                            val regionEntity = RegionEntity(
                                regionId = region?.regionId ?: 0L,
                                name = name.trim()
                            )

                            val result = if (isNew) {
                                viewModel.addRegion(regionEntity)
                            } else {
                                viewModel.updateRegion(regionEntity)
                            }

                            if (result.isSuccess) {
                                snackbarHostState.showSnackbar(
                                    if (isNew) "Región creada" else "Región actualizada"
                                )
                                navController.popBackStack()
                            } else {
                                snackbarHostState.showSnackbar("Error: ${result.exceptionOrNull()?.message}")
                            }
                        }
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Eliminar Región") },
                text = { Text("¿Estás seguro? Las comunas de esta región también serán afectadas.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                region?.let {
                                    val result = viewModel.deleteRegion(it)
                                    if (result.isSuccess) {
                                        snackbarHostState.showSnackbar("Región eliminada")
                                        navController.popBackStack()
                                    } else {
                                        snackbarHostState.showSnackbar("Error al eliminar")
                                    }
                                }
                            }
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}