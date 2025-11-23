package com.example.looprex.ui.screens.admin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.inputs.DropdownField
import com.example.looprex.ui.components.profile.EditableField
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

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
    val context = LocalContext.current

    val isNew = productId == "new"
    val product = if (!isNew) {
        uiState.products.find { it.productId == productId.toLongOrNull() }
    } else null

    var name by remember { mutableStateOf(product?.name ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var price by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var stock by remember { mutableStateOf(product?.stock?.toString() ?: "") }
    var selectedCategoryId by remember { mutableStateOf(product?.categoryId) }

    // Estado para la foto del producto
    // Si el producto tiene foto, inicializar con null (se mostrará desde product.productPhoto)
    var productPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var showImageOptionsDialog by remember { mutableStateOf(false) }

    // Flag para saber si el usuario eliminó la imagen
    var imageDeleted by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }

    // Launcher para la cámara
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCaptureUri != null) {
            productPhotoUri = pendingCaptureUri
            imageDeleted = false
        }
        pendingCaptureUri = null
    }

    // Launcher para la galería
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            productPhotoUri = it
            imageDeleted = false
        }
    }

    fun validate(): Boolean {
        nameError = if (name.isBlank()) "El nombre es obligatorio" else null
        priceError = if (price.isBlank() || price.toIntOrNull() == null || price.toInt() <= 0)
            "Precio inválido" else null
        stockError = if (stock.isBlank() || stock.toIntOrNull() == null || stock.toInt() < 0)
            "Stock inválido" else null
        categoryError = if (selectedCategoryId == null) "Selecciona una categoría" else null

        return listOf(nameError, priceError, stockError, categoryError).all { it == null }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            // Limpiar el mensaje de éxito
            viewModel.clearMessages()
            // Esperar un poco para que se complete la recarga
            kotlinx.coroutines.delay(300)
            // Volver
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            // Limpiar el mensaje de error
            viewModel.clearMessages()
        }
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

            Spacer(modifier = Modifier.height(8.dp))

            // Sección de imagen del producto
            Text(
                text = "Imagen del Producto",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Preview de la imagen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp) // Altura fija más pequeña
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showImageOptionsDialog = true },
                contentAlignment = Alignment.Center
            ) {
                // Mostrar imagen nueva, existente, o placeholder
                when {
                    // 1. Si hay una imagen nueva seleccionada
                    productPhotoUri != null -> {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(productPhotoUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Imagen del producto",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    // 2. Si hay una imagen existente y no fue eliminada
                    !imageDeleted && product?.productPhoto != null -> {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(product.productPhoto)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Imagen del producto",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    // 3. Placeholder si no hay imagen
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Toca para añadir imagen",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Botones de acción de imagen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showImageOptionsDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Seleccionar")
                }

                // Mostrar botón eliminar si hay imagen (nueva o existente)
                if (productPhotoUri != null || (!imageDeleted && product?.productPhoto != null)) {
                    OutlinedButton(
                        onClick = {
                            productPhotoUri = null
                            imageDeleted = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            MainButton(
                text = if (isNew) "Crear Producto" else "Guardar Cambios",
                onClick = {
                    if (validate()) {
                        // Determinar qué foto enviar
                        val photoToSave = when {
                            // Si hay una nueva foto seleccionada, convertirla a Base64
                            productPhotoUri != null -> {
                                Log.d("ProductEdit", "Converting new photo: $productPhotoUri")
                                uriToBase64(context, productPhotoUri!!)
                            }
                            // Si se eliminó la imagen, enviar null
                            imageDeleted -> {
                                Log.d("ProductEdit", "Image deleted, sending null")
                                null
                            }
                            // Si no se tocó la imagen, mantener la existente
                            else -> {
                                Log.d("ProductEdit", "Keeping existing photo")
                                product?.productPhoto
                            }
                        }

                        Log.d("ProductEdit", "Photo to save: ${photoToSave?.take(50)}")

                        if (isNew) {
                            viewModel.addProduct(
                                name = name.trim(),
                                description = description.trim(),
                                price = price.toInt(),
                                stock = stock.toInt(),
                                productPhoto = photoToSave,
                                categoryId = selectedCategoryId!!,
                                statusId = 1L
                            )
                        } else {
                            viewModel.updateProduct(
                                productId = product!!.productId!!,
                                name = name.trim(),
                                description = description.trim(),
                                price = price.toInt(),
                                stock = stock.toInt(),
                                productPhoto = photoToSave,
                                categoryId = selectedCategoryId!!,
                                statusId = product.statusId
                            )
                        }
                    }
                }
            )
        }

        // Diálogo de opciones de imagen
        if (showImageOptionsDialog) {
            AlertDialog(
                onDismissRequest = { showImageOptionsDialog = false },
                title = { Text("Seleccionar imagen") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = {
                                showImageOptionsDialog = false
                                pickImageLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Galería")
                        }

                        TextButton(
                            onClick = {
                                showImageOptionsDialog = false
                                val timeStamp = SimpleDateFormat(
                                    "yyyyMMdd_HHmmss",
                                    Locale.getDefault()
                                ).format(Date())
                                val storageDir = File(context.cacheDir, "images").apply {
                                    if (!exists()) mkdirs()
                                }
                                val photoFile = File(storageDir, "PRODUCT_$timeStamp.jpg")
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    photoFile
                                )
                                pendingCaptureUri = uri
                                takePictureLauncher.launch(uri)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cámara")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showImageOptionsDialog = false }) {
                        Text("Cancelar")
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
                            product?.productId?.let { productId ->
                                viewModel.deleteProduct(productId)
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

/**
 * Convierte una URI de imagen a Base64 optimizado
 * - Redimensiona a máximo 800px de ancho
 * - Comprime a 80% calidad JPEG
 * - Retorna string Base64 con prefijo data:image/jpeg;base64,
 */
private fun uriToBase64(context: Context, uri: Uri): String? {
    return try {
        Log.d("ProductEdit", "Converting URI to Base64: $uri")
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        if (originalBitmap == null) {
            Log.e("ProductEdit", "Failed to decode bitmap from URI")
            return null
        }

        Log.d("ProductEdit", "Bitmap decoded: ${originalBitmap.width}x${originalBitmap.height}")

        // Redimensionar para optimizar tamaño (máximo 400px de ancho para BD pequeña)
        val maxWidth = 400
        val bitmap = if (originalBitmap.width > maxWidth) {
            val ratio = originalBitmap.width.toFloat() / originalBitmap.height.toFloat()
            val newHeight = (maxWidth / ratio).toInt()
            Bitmap.createScaledBitmap(originalBitmap, maxWidth, newHeight, true).also {
                // Liberar el bitmap original para evitar memory leaks
                if (it != originalBitmap) originalBitmap.recycle()
            }
        } else {
            originalBitmap
        }

        // Comprimir a JPEG con 60% calidad (menor tamaño)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
        val bytes = outputStream.toByteArray()

        // Liberar bitmap
        bitmap.recycle()

        // Retornar Base64 con prefijo para que Coil lo reconozca
        val base64String = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val result = "data:image/jpeg;base64,$base64String"
        Log.d("ProductEdit", "Base64 generated: ${result.length} chars, first 50: ${result.take(50)}")
        return result
    } catch (e: Exception) {
        Log.e("ProductEdit", "Error converting URI to Base64", e)
        null
    }
}