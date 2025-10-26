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
import com.example.looprex.data.local.model.comuna.ComunaEntity
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.inputs.DropdownField
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComunaEditScreen(
    navController: NavHostController,
    viewModel: AdminViewModel,
    comunaId: String
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isNew = comunaId == "new"
    val comuna = if (!isNew) {
        uiState.comunas.find { it.comunaId == comunaId.toLongOrNull() }
    } else null

    var name by remember { mutableStateOf(comuna?.name ?: "") }
    var selectedRegionId by remember { mutableStateOf(comuna?.regionId) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var regionError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        nameError = if (name.isBlank()) "El nombre es obligatorio" else null
        regionError = if (selectedRegionId == null) "Selecciona una región" else null
        return listOf(nameError, regionError).all { it == null }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isNew) "Nueva Comuna" else "Editar Comuna",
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
                label = "Nombre de la Comuna",
                value = name,
                onValueChange = { name = it },
                isError = nameError != null,
                errorText = nameError
            )

            DropdownField(
                label = "Región",
                selectedItem = uiState.regions.find { it.regionId == selectedRegionId },
                items = uiState.regions,
                onItemSelected = { selectedRegionId = it.regionId },
                itemLabel = { it.name },
                isError = regionError != null,
                errorText = regionError
            )

            Spacer(modifier = Modifier.height(16.dp))

            MainButton(
                text = if (isNew) "Crear Comuna" else "Guardar Cambios",
                onClick = {
                    if (validate()) {
                        scope.launch {
                            val comunaEntity = ComunaEntity(
                                comunaId = comuna?.comunaId ?: 0L,
                                name = name.trim(),
                                regionId = selectedRegionId!!
                            )

                            val result = if (isNew) {
                                viewModel.addComuna(comunaEntity)
                            } else {
                                viewModel.updateComuna(comunaEntity)
                            }

                            if (result.isSuccess) {
                                snackbarHostState.showSnackbar(
                                    if (isNew) "Comuna creada" else "Comuna actualizada"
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
                title = { Text("Eliminar Comuna") },
                text = { Text("¿Estás seguro? Las direcciones en esta comuna serán afectadas.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                comuna?.let {
                                    val result = viewModel.deleteComuna(it)
                                    if (result.isSuccess) {
                                        snackbarHostState.showSnackbar("Comuna eliminada")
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