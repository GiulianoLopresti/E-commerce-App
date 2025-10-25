package com.example.looprex.ui.screens.buys

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.PaymentMethodSelector
import com.example.looprex.ui.components.common.cards.CartSummary
import com.example.looprex.ui.viewmodel.cart.CartViewModel
import com.example.looprex.ui.viewmodel.checkout.CheckoutViewModel
import com.example.looprex.data.local.model.address.AddressEntity
import com.example.looprex.data.local.model.user.UserEntity
import com.example.looprex.ui.components.state.LoadingOverlayWithProgress


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavHostController,
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    userId: Long
) {
    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val checkoutState by checkoutViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        checkoutViewModel.loadUserData(userId)
    }

    LaunchedEffect(checkoutState.success) {
        if (checkoutState.success) {
            navController.navigate("detail/${checkoutState.orderNumber}") {
                popUpTo("home") { inclusive = false }
            }
            checkoutViewModel.clearCheckoutResult()
        }
    }

    LaunchedEffect(checkoutState.isSubmitting) {
        android.util.Log.d("CheckoutScreen", " isSubmitting cambió a: ${checkoutState.isSubmitting}")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Checkout",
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "Detalles de facturación",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                AddressSection(
                    address = checkoutState.address,
                    comuna = checkoutState.comuna?.name,
                    region = checkoutState.region?.name,
                    hasMissingData = checkoutState.missingData.contains("Dirección"),
                    onEdit = { navController.navigate("address") }
                )

                PersonalDataSection(
                    user = checkoutState.user,
                    hasMissingData = checkoutState.missingData.contains("RUT"),
                    onEdit = { navController.navigate("personalData") }
                )

                PaymentMethodSelector(
                    selectedMethod = checkoutState.selectedPaymentMethod,
                    onMethodSelected = checkoutViewModel::selectPaymentMethod
                )

                CartSummary(
                    subtotal = cartState.subtotal,
                    iva = cartState.iva,
                    shipping = cartState.shipping,
                    total = cartState.total
                )

                if (checkoutState.errorMsg != null) {
                    Text(
                        text = checkoutState.errorMsg!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (checkoutState.missingData.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Completa los datos faltantes: ${checkoutState.missingData.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                MainButton(
                    text = "Realizar pedido",
                    onClick = {
                        checkoutViewModel.placeOrder(
                            cartItems = cartState.items,
                            quantities = cartState.quantities,
                            subtotal = cartState.subtotal,
                            iva = cartState.iva,
                            shipping = cartState.shipping,
                            total = cartState.total
                        )
                    },
                    enabled = checkoutState.missingData.isEmpty() && !checkoutState.isSubmitting,
                    isLoading = checkoutState.isSubmitting
                )
            }
        }
        LoadingOverlayWithProgress(
            isLoading = checkoutState.isSubmitting,
            progress = checkoutState.loadingProgress,
            message = checkoutState.loadingMessage
        )
    }
}


@Composable
private fun AddressSection(
    address: AddressEntity?,
    comuna: String?,
    region: String?,
    hasMissingData: Boolean, //??
    onEdit: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Dirección",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (address != null) {
                DataField(label = "Calle", value = address.street)
                DataField(label = "Número", value = address.number)
                DataField(label = "Comuna", value = comuna ?: "No especificada")
                DataField(label = "Región", value = region ?: "No especificada")
            } else {
                Text(
                    text = "Debes agregar una dirección",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun PersonalDataSection(
    user: UserEntity?,
    hasMissingData: Boolean,
    onEdit: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiary
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Datos personales",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (user != null) {
                DataField(
                    label = "Rut",
                    value = user.rut.ifBlank { "No especificado" },
                    isError = user.rut.isBlank()
                )
                DataField(label = "Nombre completo", value = "${user.name} ${user.lastName}")
                DataField(label = "Correo", value = user.email)
                DataField(label = "Teléfono", value = user.phone)
            } else {
                Text(
                    text = "No se pudieron cargar los datos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun DataField(
    label: String,
    value: String,
    isError: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}