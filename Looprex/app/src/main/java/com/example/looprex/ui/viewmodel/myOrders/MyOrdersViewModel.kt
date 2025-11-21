package com.example.looprex.ui.viewmodel.myOrders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.remote.dto.BuyDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.StatusDto
import com.example.looprex.data.repository.BuyRepository
import com.example.looprex.data.repository.DetailRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.data.repository.StatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductInOrder(
    val product: ProductDto,
    val quantity: Int,
    val subtotal: Int
)

data class OrderItemWithDetails(
    val buy: BuyDto,
    val status: StatusDto,
    val products: List<ProductInOrder>,
    val totalProducts: Int
)

data class MyOrdersUiState(
    val orders: List<OrderItemWithDetails> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class MyOrdersViewModel(
    private val buyRepository: BuyRepository,
    private val detailRepository: DetailRepository,
    private val statusRepository: StatusRepository,
    private val productRepository: ProductRepository,
): ViewModel() {

    private val _uiState = MutableStateFlow(MyOrdersUiState())
    val uiState: StateFlow<MyOrdersUiState> = _uiState

    fun loadOrders(userId: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val buysResult = buyRepository.getBuysByUser(userId)
                val buys = buysResult.getOrElse { emptyList() }

                val orders = buys.mapNotNull { buy ->
                    try {
                        val detailsResult = detailRepository.getDetailsByBuy(buy.buyId ?: 0L)
                        val details = detailsResult.getOrElse { emptyList() }

                        if (details.isEmpty()) return@mapNotNull null

                        val productsInOrder = details.mapNotNull { detail ->
                            val productResult = productRepository.getProductById(detail.productId)
                            val product = productResult.getOrNull()

                            if (product != null) {
                                ProductInOrder(
                                    product = product,
                                    quantity = detail.quantity,
                                    subtotal = detail.subtotal
                                )
                            } else null
                        }

                        val statusResult = statusRepository.getStatusById(buy.statusId)
                        val status = statusResult.getOrNull()

                        if (status != null && productsInOrder.isNotEmpty()) {
                            OrderItemWithDetails(
                                buy = buy,
                                status = status,
                                products = productsInOrder,
                                totalProducts = details.size
                            )
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                }

                _uiState.update {
                    it.copy(
                        orders = orders.sortedByDescending { order -> order.buy.buyDate },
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