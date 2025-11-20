package com.example.looprex.ui.viewmodel.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.address.AddressEntity
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.comuna.ComunaEntity
import com.example.looprex.data.local.model.detail.DetailEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.region.RegionEntity
import com.example.looprex.data.remote.dto.UserDto
import com.example.looprex.data.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val user: UserDto? = null,
    val address: AddressEntity? = null,
    val comuna: ComunaEntity? = null,
    val region: RegionEntity? = null,
    val selectedPaymentMethod: String = "Transferencia",
    val isSubmitting: Boolean = false,
    val loadingProgress: Float = 0f,
    val loadingMessage: String = "",
    val success: Boolean = false,
    val orderNumber: String? = null,
    val errorMsg: String? = null,
    val missingData: List<String> = emptyList(),
    val finalSubtotal: Int = 0,
    val finalIva: Int = 0,
    val finalShipping: Int = 0,
    val finalTotal: Int = 0,
)

class CheckoutViewModel(
    private val userRepository: UserRepository,
    private val addressRepository: AddressRepository,
    private val comunaRepository: ComunaRepository,
    private val regionRepository: RegionRepository,
    private val buyRepository: BuyRepository,
    private val detailRepository: DetailRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState

    fun loadUserData(userId: Long) {
        viewModelScope.launch {
            try {
                val userResult = userRepository.getUserById(userId)
                val user = userResult.getOrNull()

                if (user == null) {
                    _uiState.update {
                        it.copy(
                            errorMsg = "Usuario no encontrado"
                        )
                    }
                    return@launch
                }
                val addresses = addressRepository.getAddressesByUser(userId)
                val address = addresses.firstOrNull()

                val comuna = address?.let { comunaRepository.getComunaById(it.comunaId) }
                val region = comuna?.let { regionRepository.getRegionById(it.regionId) }

                val missing = mutableListOf<String>()
                if (address == null) missing.add("Dirección")
                if (user.rut.isBlank()) missing.add("RUT")

                _uiState.update {
                    it.copy(
                        user = user,
                        address = address,
                        comuna = comuna,
                        region = region,
                        missingData = missing
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMsg = "Error al cargar datos: ${e.message}")
                }
            }
        }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun placeOrder(
        cartItems: Map<Long, ProductEntity>,
        quantities: Map<Long, Int>,
        subtotal: Int,
        iva: Int,
        shipping: Int,
        total: Int
    ) {
        val state = _uiState.value

        // Validaciones previas
        if (state.user == null) {
            _uiState.update { it.copy(errorMsg = "Usuario no encontrado") }
            return
        }

        if (state.address == null) {
            _uiState.update { it.copy(errorMsg = "Dirección no encontrada") }
            return
        }

        if (cartItems.isEmpty()) {
            _uiState.update { it.copy(errorMsg = "El carrito está vacío") }
            return
        }

        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMsg = null)
            }

            try {

                val stockValidation = validateStock(cartItems, quantities)
                if (!stockValidation.isValid) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMsg = stockValidation.errorMessage
                        )
                    }
                    return@launch
                }

                val orderNumber = generateOrderNumber()

                val buy = BuyEntity(
                    orderNumber = orderNumber,
                    buyDate = System.currentTimeMillis(),
                    subtotal = subtotal,
                    iva = iva,
                    shipping = shipping,
                    total = total,
                    paymentMethod = state.selectedPaymentMethod,
                    statusId = 3L, // Pendiente
                    addressId = state.address.addressId,
                    userId = state.user.userId ?: 0L
                )

                val buyResult = buyRepository.insertBuy(buy)

                if (buyResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMsg = buyResult.exceptionOrNull()?.message ?: "Error al crear la orden"
                        )
                    }
                    return@launch
                }

                val buyId = buyResult.getOrNull()
                if (buyId == null) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMsg = "Error al obtener ID de compra"
                        )
                    }
                    return@launch
                }

                val detailsResult = createDetailsAndUpdateStock(buyId, cartItems, quantities)

                if (detailsResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMsg = "Error al procesar productos: ${detailsResult.exceptionOrNull()?.message}"
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        success = true,
                        orderNumber = orderNumber,
                        finalSubtotal = subtotal,
                        finalIva = iva,
                        finalShipping = shipping,
                        finalTotal = total
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMsg = "Error crítico: ${e.message}"
                    )
                }
            }
        }
    }

    private suspend fun validateStock(
        cartItems: Map<Long, ProductEntity>,
        quantities: Map<Long, Int>
    ): StockValidationResult {
        cartItems.forEach { (productId, cartProduct) ->
            val quantity = quantities[productId] ?: 0

            val currentProduct = productRepository.getProductById(productId)

            if (currentProduct == null) {
                return StockValidationResult(
                    isValid = false,
                    errorMessage = "Producto ${cartProduct.name} no encontrado"
                )
            }

            if (currentProduct.stock < quantity) {
                return StockValidationResult(
                    isValid = false,
                    errorMessage = "Stock insuficiente para ${cartProduct.name}. Disponible: ${currentProduct.stock}"
                )
            }
        }

        return StockValidationResult(isValid = true)
    }

    private suspend fun createDetailsAndUpdateStock(
        buyId: Long,
        cartItems: Map<Long, ProductEntity>,
        quantities: Map<Long, Int>
    ): Result<Unit> {
        return try {
            cartItems.forEach { (productId, product) ->
                val quantity = quantities[productId] ?: 0

                if (quantity <= 0) return@forEach

                val detail = DetailEntity(
                    buyId = buyId,
                    productId = productId,
                    quantity = quantity,
                    unitPrice = product.price,
                    subtotal = product.price * quantity
                )

                detailRepository.insertDetail(detail)

                val currentProduct = productRepository.getProductById(productId)
                currentProduct?.let {
                    val newStock = it.stock - quantity

                    if (newStock < 0) {
                        throw IllegalStateException("Stock negativo para producto: ${it.name}")
                    }

                    val updatedProduct = it.copy(stock = newStock)
                    productRepository.updateProduct(updatedProduct)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun clearCheckoutResult() {
        _uiState.update { it.copy(success = false, errorMsg = null, orderNumber = null) }
    }

    private fun generateOrderNumber(): String {
        val timestamp = System.currentTimeMillis()
        return "LPX-${timestamp.toString().takeLast(8)}"
    }
}

private data class StockValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)