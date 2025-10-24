package com.example.looprex.ui.viewmodel.myOrders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.status.StatusEntity
import com.example.looprex.data.repository.BuyRepository
import com.example.looprex.data.repository.DetailRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.data.repository.StatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderItem(
    val buy: BuyEntity,
    val status: StatusEntity,
    val firstProduct: ProductEntity,
    val productCount: Int
)

data class MyOrdersUiState(
    val orders: List<OrderItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class MyOrdersViewModel (
    private val buyRepository: BuyRepository,
    private val detailRepository: DetailRepository,
    private val statusRepository: StatusRepository,
    private val productRepository: ProductRepository,
): ViewModel() {
    private val _uiState = MutableStateFlow((MyOrdersUiState()))
    val uiState: StateFlow<MyOrdersUiState> = _uiState

    fun loadOrders(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(
                isLoading = true,
                error = null
            ) }

            try {
                val buys = buyRepository.getBuysByUser(userId)

                val orders = buys.mapNotNull { buy ->
                    try {
                        // Obtener detalles de la compra
                        val details = detailRepository.getDetailsByBuy(buy.buyId)

                        if (details.isEmpty()) return@mapNotNull null

                        // Obtener el primer producto
                        val firstProductId = details.first().productId
                        val firstProduct = productRepository.getProductById(firstProductId)

                        // Obtener estado
                        val status = statusRepository.getStatusById(buy.statusId)

                        if (firstProduct != null && status != null) {
                            OrderItem(
                                buy = buy,
                                status = status,
                                firstProduct = firstProduct,
                                productCount = details.size
                            )
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                }

                _uiState.update {
                    it.copy(
                        orders = orders,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar pedidos: ${e.message}"
                    )
                }
            }
        }
    }

    fun refreshOrders(userId: Long) {
        loadOrders(userId)
    }
}