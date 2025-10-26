package com.example.looprex.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.category.CategoryEntity
import com.example.looprex.data.local.model.comuna.ComunaEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.region.RegionEntity
import com.example.looprex.data.local.model.status.StatusEntity
import com.example.looprex.data.local.model.user.UserEntity
import com.example.looprex.data.repository.*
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
    val regions: List<RegionEntity> = emptyList(),
    val comunas: List<ComunaEntity> = emptyList(),

    val isLoading: Boolean = true,
    val currentTab: Int = 0, // 0: Productos, 1: Categorías, 2: Usuarios, 3: Regiones
    val error: String? = null,
    val successMessage: String? = null
)

class AdminViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository,
    private val buyRepository: BuyRepository,
    private val statusRepository: StatusRepository,
    private val regionRepository: RegionRepository,
    private val comunaRepository: ComunaRepository,
    private val addressRepository: AddressRepository,
    private val detailRepository: DetailRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState

    init {
        loadAllData()
    }

    fun loadAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val products = productRepository.getAllProducts()
                val categories = categoryRepository.getAllCategories()
                val users = userRepository.getAllUsers()
                val orders = buyRepository.getAllBuys()
                val statuses = statusRepository.getAllStatuses()
                val regions = regionRepository.getAllRegions()
                val comunas = comunaRepository.getAllComunas()

                _uiState.update {
                    it.copy(
                        products = products,
                        categories = categories,
                        users = users,
                        orders = orders,
                        statuses = statuses,
                        regions = regions,
                        comunas = comunas,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Error: ${e.message}")
                }
            }
        }
    }

    fun setCurrentTab(tab: Int) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    // ========== PRODUCTOS ==========
    suspend fun addProduct(product: ProductEntity): Result<Long> {
        return try {
            val result = productRepository.insertProduct(product)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Producto añadido") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateProduct(product: ProductEntity): Result<Unit> {
        return try {
            val result = productRepository.updateProduct(product)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Producto actualizado") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(product: ProductEntity): Result<Unit> {
        return try {
            val result = productRepository.deleteProduct(product)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Producto eliminado") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    // ========== CATEGORÍAS ==========
    suspend fun addCategory(category: CategoryEntity): Result<Long> {
        return try {
            val result = categoryRepository.insertCategory(category)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Categoría añadida") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateCategory(category: CategoryEntity): Result<Unit> {
        return try {
            val result = categoryRepository.updateCategory(category)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Categoría actualizada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(category: CategoryEntity): Result<Unit> {
        return try {
            val result = categoryRepository.deleteCategory(category)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Categoría eliminada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    // ========== REGIONES ==========
    suspend fun addRegion(region: RegionEntity): Result<Long> {
        return try {
            val result = regionRepository.insertRegion(region)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Región añadida") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateRegion(region: RegionEntity): Result<Unit> {
        return try {
            val result = regionRepository.updateRegion(region)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Región actualizada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteRegion(region: RegionEntity): Result<Unit> {
        return try {
            val result = regionRepository.deleteRegion(region)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Región eliminada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    // ========== COMUNAS ==========
    suspend fun addComuna(comuna: ComunaEntity): Result<Long> {
        return try {
            val result = comunaRepository.insertComuna(comuna)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Comuna añadida") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateComuna(comuna: ComunaEntity): Result<Unit> {
        return try {
            val result = comunaRepository.updateComuna(comuna)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Comuna actualizada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteComuna(comuna: ComunaEntity): Result<Unit> {
        return try {
            val result = comunaRepository.deleteComuna(comuna)
            if (result.isSuccess) {
                loadAllData()
                _uiState.update { it.copy(successMessage = "Comuna eliminada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    // ========== ÓRDENES ==========
    suspend fun getUserOrders(userId: Long): List<BuyEntity> {
        return buyRepository.getBuysByUser(userId)
    }

    suspend fun getOrderDetails(buyId: Long) = detailRepository.getDetailsByBuy(buyId)

    suspend fun getUserAddress(userId: Long) = addressRepository.getAddressesByUser(userId).firstOrNull()

    fun updateOrderStatus(orderId: Long, newStatusId: Long) {
        viewModelScope.launch {
            try {
                val order = buyRepository.getBuyById(orderId)
                if (order != null) {
                    val updatedOrder = order.copy(statusId = newStatusId)
                    val result = buyRepository.updateBuy(updatedOrder)

                    if (result.isSuccess) {
                        if (newStatusId == 5L) { // Cancelado
                            val details = detailRepository.getDetailsByBuy(orderId)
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