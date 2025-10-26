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
import com.example.looprex.data.local.model.category.CategoryEntity
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryEditScreen(
    navController: NavHostController,
    viewModel: AdminViewModel,
    categoryId: String
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isNew = categoryId == "new"
    val category = if (!isNew) {
        uiState.categories.find { it.categoryId == categoryId.toLongOrNull() }
    } else null

    var name by remember { mutableStateOf(category?.name ?: "") }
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
                        text = if (isNew) "Nueva Categoría" else "Editar Categoría",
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
                label = "Nombre",
                value = name,
                onValueChange = { name = it },
                isError = nameError != null,
                errorText = nameError
            )

            Spacer(modifier = Modifier.height(16.dp))

            MainButton(
                text = if (isNew) "Crear Categoría" else "Guardar Cambios",
                onClick = {
                    if (validate()) {
                        scope.launch {
                            val categoryEntity = CategoryEntity(
                                categoryId = category?.categoryId ?: 0L,
                                name = name.trim()
                            )

                            val result = if (isNew) {
                                viewModel.addCategory(categoryEntity)
                            } else {
                                viewModel.updateCategory(categoryEntity)
                            }

                            if (result.isSuccess) {
                                snackbarHostState.showSnackbar(
                                    if (isNew) "Categoría creada" else "Categoría actualizada"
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
                title = { Text("Eliminar Categoría") },
                text = { Text("¿Estás seguro? Los productos de esta categoría quedarán sin categoría.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                category?.let {
                                    val result = viewModel.deleteCategory(it)
                                    if (result.isSuccess) {
                                        snackbarHostState.showSnackbar("Categoría eliminada")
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