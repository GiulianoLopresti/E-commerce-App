package com.example.looprex.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.inputs.DropdownField
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditScreen(
    navController: NavHostController,
    viewModel: AdminViewModel,
    productId: String
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isNew = productId == "new"
    val product = if (!isNew) {
        uiState.products.find { it.productId == productId.toLongOrNull() }
    } else null

    var name by remember { mutableStateOf(product?.name ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var price by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var stock by remember { mutableStateOf(product?.stock?.toString() ?: "") }
    var selectedCategoryId by remember { mutableStateOf(product?.categoryId) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        nameError = if (name.isBlank()) "El nombre es obligatorio" else null
        priceError = if (price.isBlank() || price.toIntOrNull() == null || price.toInt() <= 0)
            "Precio inválido" else null
        stockError = if (stock.isBlank() || stock.toIntOrNull() == null || stock.toInt() < 0)
            "Stock inválido" else null
        categoryError = if (selectedCategoryId == null) "Selecciona una categoría" else null

        return listOf(nameError, priceError, stockError, categoryError).all { it == null }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isNew) "Nuevo Producto" else "Editar Producto",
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

            EditableField(
                label = "Descripción",
                value = description,
                onValueChange = { description = it }
            )

            EditableField(
                label = "Precio",
                value = price,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) price = it
                },
                isError = priceError != null,
                errorText = priceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            EditableField(
                label = "Stock",
                value = stock,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) stock = it
                },
                isError = stockError != null,
                errorText = stockError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            DropdownField(
                label = "Categoría",
                selectedItem = uiState.categories.find { it.categoryId == selectedCategoryId },
                items = uiState.categories,
                onItemSelected = { selectedCategoryId = it.categoryId },
                itemLabel = { it.name },
                isError = categoryError != null,
                errorText = categoryError
            )

            Spacer(modifier = Modifier.height(16.dp))

            MainButton(
                text = if (isNew) "Crear Producto" else "Guardar Cambios",
                onClick = {
                    if (validate()) {
                        scope.launch {
                            val result = if (isNew) {
                                viewModel.addProduct(
                                    name = name.trim(),
                                    description = description.trim(),
                                    price = price.toInt(),
                                    stock = stock.toInt(),
                                    productPhoto = null,
                                    categoryId = selectedCategoryId!!,
                                    statusId = 1L // Activo por defecto
                                )
                            } else {
                                viewModel.updateProduct(
                                    productId = product!!.productId!!,
                                    name = name.trim(),
                                    description = description.trim(),
                                    price = price.toInt(),
                                    stock = stock.toInt(),
                                    productPhoto = product.productPhoto,
                                    categoryId = selectedCategoryId!!,
                                    statusId = product.statusId
                                )
                            }

                            if (result.isSuccess) {
                                snackbarHostState.showSnackbar(
                                    if (isNew) "Producto creado" else "Producto actualizado"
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
                title = { Text("Eliminar Producto") },
                text = { Text("¿Estás seguro de que quieres eliminar este producto?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                product?.let {
                                    val result = viewModel.deleteProduct(it.productId!!)
                                    if (result.isSuccess) {
                                        snackbarHostState.showSnackbar("Producto eliminado")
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
