package com.example.looprex.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.database.AppDatabase
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.category.CategoryEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.status.StatusEntity
import com.example.looprex.data.local.model.user.UserEntity
import com.example.looprex.data.repository.BuyRepository
import com.example.looprex.data.repository.CategoryRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.data.repository.StatusRepository
import com.example.looprex.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(

    val products: List<ProductEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val users: List<UserEntity> = emptyList(),
    val orders: List<BuyEntity> = emptyList(),
    val statuses: List<StatusEntity> = emptyList(),

    // Estados
    val isLoading: Boolean = true,
    val currentTab: Int = 0, // 0: Productos, 1: Usuarios, 2: Órdenes
    val error: String? = null,
    val successMessage: String? = null
)

class AdminViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository,
    private val buyRepository: BuyRepository,
    private val statusRepository: StatusRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState

    init {
        loadAllData()
    }
    fun loadAllData(){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val products = productRepository.getAllProducts()
                val categories = categoryRepository.getAllCategories()
                val users = userRepository.getAllUsers()
                val orders = buyRepository.getAllBuys()
                val statuses = statusRepository.getAllStatuses()

                _uiState.update {
                    it.copy(
                        products = products,
                        categories = categories,
                        users = users,
                        orders = orders,
                        statuses = statuses,
                        isLoading = false
                    )
                }
            }catch (e: Exception) {
                _uiState
            }
        }
    }

    fun setCurrentTab(tab: Int) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    // ========== PRODUCTOS ==========

    fun addProduct(product: ProductEntity) {
        viewModelScope.launch {
            try {
                val result = productRepository.updateProduct(product)
                if (result.isSuccess) {
                    loadAllData()
                    _uiState.update { it.copy(successMessage = "Producto añadido") }
                } else {
                    _uiState.update { it.copy(error = "Error al añadir producto") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateProduct(product: ProductEntity) {
        viewModelScope.launch {
            try {
                val result = productRepository.updateProduct(product)
                if (result.isSuccess) {
                    loadAllData()
                    _uiState.update { it.copy(successMessage = "Producto actualizado") }
                } else {
                    _uiState.update { it.copy(error = "Error al actualizar producto") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateOrderStatus(orderId: Long, newStatusId: Long) {
        viewModelScope.launch {
            try {
                val order = buyRepository.getBuyById(orderId)
                if (order != null) {
                    val oldStatusId = order.statusId
                    val updatedOrder = order.copy(statusId = newStatusId)
                    val result = buyRepository.updateBuy(updatedOrder)

                    if (result.isSuccess) {
                        if (newStatusId == 5L) {
                            val details = com.example.looprex.data.repository.DetailRepository(
                                AppDatabase.getInstance(android.app.Application()).detailDao()
                            ).getDetailsByBuy(orderId)

                            details.forEach { detail ->
                                val product = productRepository.getProductById(detail.productId)
                                product?.let {
                                    val updatedProduct = it.copy(stock = it.stock + detail.quantity)
                                    productRepository.updateProduct(updatedProduct)
                                }
                            }
                        }
                        loadAllData()
                        _uiState.update { it.copy(successMessage = "Estado actualizado") }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }


}