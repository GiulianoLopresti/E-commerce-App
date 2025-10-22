package com.example.looprex.ui.viewmodel.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.address.AddressEntity
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.comuna.ComunaEntity
import com.example.looprex.data.local.model.detail.DetailEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.region.RegionEntity
import com.example.looprex.data.local.model.user.UserEntity
import com.example.looprex.data.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val user: UserEntity? = null,
    val address: AddressEntity? = null,
    val comuna: ComunaEntity? = null,
    val region: RegionEntity? = null,
    val selectedPaymentMethod: String = "Transferencia",
    val isSubmitting: Boolean = false,
    val success: Boolean = false,
    val orderNumber: String? = null,
    val errorMsg: String? = null,
    val missingData: List<String> = emptyList(),
    val finalSubtotal: Double = 0.0,
    val finalIva: Double = 0.0,
    val finalShipping: Double = 0.0,
    val finalTotal: Double = 0.0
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
                val user = userRepository.getUserById(userId)
                val addresses = addressRepository.getAddressesByUser(userId)
                val address = addresses.firstOrNull()

                val comuna = address?.let { comunaRepository.getComunaById(it.comunaId) }
                val region = comuna?.let { regionRepository.getRegionById(it.regionId) }

                val missing = mutableListOf<String>()
                if (address == null) missing.add("Dirección")
                if (user?.rut.isNullOrBlank()) missing.add("RUT")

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

    //confirmacion de orden
    fun placeOrder(
        cartItems: Map<Long, ProductEntity>,
        quantities: Map<Long, Int>,
        subtotal: Double,
        iva: Double,
        shipping: Double,
        total: Double
    ) {
        val state = _uiState.value

        if (state.user == null || state.address == null) {
            _uiState.update { it.copy(errorMsg = "Faltan datos obligatorios") }
            return
        }

        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMsg = null) }

            try {
                // Generar número de orden
                val orderNumber = generateOrderNumber()

                // Crear BuyEntity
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
                    userId = state.user.userId
                )

                val buyResult = buyRepository.insertBuy(buy)

                if (buyResult.isSuccess) {
                    val buyId = buyResult.getOrNull()!!

                    // Crear DetailEntity por cada producto
                    cartItems.forEach { (productId, product) ->
                        val quantity = quantities[productId] ?: 0
                        val detail = DetailEntity(
                            buyId = buyId,
                            productId = productId,
                            quantity = quantity,
                            unitPrice = product.price,
                            subtotal = product.price * quantity
                        )
                        detailRepository.insertDetail(detail)

                        // Actualizar stock
                        val updatedProduct = product.copy(stock = product.stock - quantity)
                        productRepository.updateProduct(updatedProduct)
                    }

                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            success = true,
                            orderNumber = orderNumber,
                            finalIva = iva,
                            finalSubtotal = subtotal,
                            finalShipping = shipping,
                            finalTotal = total
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMsg = "Error al crear la orden"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMsg = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearCheckoutResult() {
        _uiState.update { it.copy(success = false, errorMsg = null, orderNumber = null) }
    }

    private fun generateOrderNumber(): String {
        val timestamp = System.currentTimeMillis()
        return "ORD-${timestamp.toString().takeLast(8)}"
    }
}