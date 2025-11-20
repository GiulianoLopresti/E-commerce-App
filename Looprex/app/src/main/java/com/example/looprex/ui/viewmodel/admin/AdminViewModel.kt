package com.example.looprex.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.local.model.category.CategoryEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.data.local.model.status.StatusEntity
import com.example.looprex.data.remote.dto.ComunaDto
import com.example.looprex.data.remote.dto.RegionDto
import com.example.looprex.data.remote.dto.UserDto
import com.example.looprex.data.repository.*
import com.example.looprex.utils.DataEventBus
import com.example.looprex.utils.ProductEvent
import com.example.looprex.utils.CategoryEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val products: List<ProductEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val users: List<UserDto> = emptyList(),
    val orders: List<BuyEntity> = emptyList(),
    val statuses: List<StatusEntity> = emptyList(),
    val regions: List<RegionDto> = emptyList(),
    val comunas: List<ComunaDto> = emptyList(),

    val isLoading: Boolean = true,
    val currentTab: Int = 0,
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

                val usersResult = userRepository.getAllUsers()
                val users = usersResult.getOrElse { emptyList() }

                val orders = buyRepository.getAllBuys()
                val statuses = statusRepository.getAllStatuses()

                val regionsResult = regionRepository.getAllRegions()
                val regions = regionsResult.getOrElse { emptyList() }

                val comunasResult = comunaRepository.getAllComunas()
                val comunas = comunasResult.getOrElse { emptyList() }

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

    // PRODUCTOS
    suspend fun addProduct(product: ProductEntity): Result<Long> {
        return try {
            val result = productRepository.insertProduct(product)
            if (result.isSuccess) {
                refreshProducts()
                _uiState.update { it.copy(successMessage = "Producto añadido") }

                result.getOrNull()?.let { productId ->
                    DataEventBus.notifyProductChange(ProductEvent.Created(productId))
                }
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
                refreshProducts()
                _uiState.update { it.copy(successMessage = "Producto actualizado") }

                DataEventBus.notifyProductChange(ProductEvent.Updated(product.productId))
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
                refreshProducts()
                _uiState.update { it.copy(successMessage = "Producto eliminado") }

                DataEventBus.notifyProductChange(ProductEvent.Deleted(product.productId))
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    private fun refreshProducts() {
        viewModelScope.launch {
            try {
                val products = productRepository.getAllProducts()
                _uiState.update { it.copy(products = products) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    // CATEGORÍAS
    suspend fun addCategory(category: CategoryEntity): Result<Long> {
        return try {
            val result = categoryRepository.insertCategory(category)
            if (result.isSuccess) {
                refreshCategories()
                _uiState.update { it.copy(successMessage = "Categoría añadida") }

                result.getOrNull()?.let { categoryId ->
                    DataEventBus.notifyCategoryChange(CategoryEvent.Created(categoryId))
                }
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
                refreshCategories()
                _uiState.update { it.copy(successMessage = "Categoría actualizada") }

                DataEventBus.notifyCategoryChange(CategoryEvent.Updated(category.categoryId))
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
                refreshCategories()
                _uiState.update { it.copy(successMessage = "Categoría eliminada") }

                DataEventBus.notifyCategoryChange(CategoryEvent.Deleted(category.categoryId))
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    private fun refreshCategories() {
        viewModelScope.launch {
            try {
                val categories = categoryRepository.getAllCategories()
                _uiState.update { it.copy(categories = categories) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    // REGIONES
    suspend fun addRegion(name: String): Result<RegionDto> {
        return try {
            val result = regionRepository.createRegion(name)
            if (result.isSuccess) {
                refreshLocations()
                _uiState.update { it.copy(successMessage = "Región añadida") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateRegion(regionId: Long, name: String): Result<RegionDto> {
        return try {
            val result = regionRepository.updateRegion(regionId, name)
            if (result.isSuccess) {
                refreshLocations()
                _uiState.update { it.copy(successMessage = "Región actualizada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteRegion(regionId: Long): Result<Unit> {
        return try {
            val result = regionRepository.deleteRegion(regionId)
            if (result.isSuccess) {
                refreshLocations()
                _uiState.update { it.copy(successMessage = "Región eliminada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    // COMUNAS
    suspend fun addComuna(name: String, regionId: Long): Result<ComunaDto> {
        return try {
            val result = comunaRepository.createComuna(name, regionId)
            if (result.isSuccess) {
                refreshLocations()
                _uiState.update { it.copy(successMessage = "Comuna añadida") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateComuna(comunaId: Long, name: String, regionId: Long): Result<ComunaDto> {
        return try {
            val result = comunaRepository.updateComuna(comunaId, name, regionId)
            if (result.isSuccess) {
                refreshLocations()
                _uiState.update { it.copy(successMessage = "Comuna actualizada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteComuna(comunaId: Long): Result<Unit> {
        return try {
            val result = comunaRepository.deleteComuna(comunaId)
            if (result.isSuccess) {
                refreshLocations()
                _uiState.update { it.copy(successMessage = "Comuna eliminada") }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    private fun refreshLocations() {
        viewModelScope.launch {
            try {
                val regionsResult = regionRepository.getAllRegions()
                val regions = regionsResult.getOrElse { emptyList() }

                val comunasResult = comunaRepository.getAllComunas()
                val comunas = comunasResult.getOrElse { emptyList() }

                _uiState.update {
                    it.copy(regions = regions, comunas = comunas)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    // ÓRDENES
    suspend fun getUserOrders(userId: Long): List<BuyEntity> {
        return buyRepository.getBuysByUser(userId)
    }

    suspend fun getOrderDetails(buyId: Long) = detailRepository.getDetailsByBuy(buyId)

    suspend fun getUserAddress(userId: Long) = addressRepository.getAddressesByUserId(userId)
        .getOrElse { emptyList() }
        .firstOrNull()

    fun updateOrderStatus(orderId: Long, newStatusId: Long) {
        viewModelScope.launch {
            try {
                val order = buyRepository.getBuyById(orderId)
                if (order != null) {
                    val updatedOrder = order.copy(statusId = newStatusId)
                    val result = buyRepository.updateBuy(updatedOrder)

                    if (result.isSuccess) {
                        if (newStatusId == 5L) {
                            val details = detailRepository.getDetailsByBuy(orderId)
                            details.forEach { detail ->
                                val product = productRepository.getProductById(detail.productId)
                                product?.let {
                                    val updatedProduct = it.copy(stock = it.stock + detail.quantity)
                                    productRepository.updateProduct(updatedProduct)
                                }
                            }
                            refreshProducts()

                            DataEventBus.notifyProductChange(ProductEvent.RefreshAll)
                        }

                        refreshOrders()
                        _uiState.update { it.copy(successMessage = "Estado actualizado") }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun refreshOrders() {
        viewModelScope.launch {
            try {
                val orders = buyRepository.getAllBuys()
                _uiState.update { it.copy(orders = orders) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}