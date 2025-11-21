package com.example.looprex.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.buy.BuyEntity
import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ComunaDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.RegionDto
import com.example.looprex.data.remote.dto.StatusDto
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
    val products: List<ProductDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val statuses: List<StatusDto> = emptyList(),
    val users: List<UserDto> = emptyList(),
    val orders: List<BuyEntity> = emptyList(),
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
    private val statusRepository: StatusRepository,
    private val userRepository: UserRepository,
    private val buyRepository: BuyRepository,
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
                val productsResult = productRepository.getAllProducts()
                val products = productsResult.getOrElse { emptyList() }

                val categoriesResult = categoryRepository.getAllCategories()
                val categories = categoriesResult.getOrElse { emptyList() }

                val statusesResult = statusRepository.getAllStatuses()
                val statuses = statusesResult.getOrElse { emptyList() }

                val usersResult = userRepository.getAllUsers()
                val users = usersResult.getOrElse { emptyList() }

                val orders = buyRepository.getAllBuys()

                val regionsResult = regionRepository.getAllRegions()
                val regions = regionsResult.getOrElse { emptyList() }

                val comunasResult = comunaRepository.getAllComunas()
                val comunas = comunasResult.getOrElse { emptyList() }

                _uiState.update {
                    it.copy(
                        products = products,
                        categories = categories,
                        statuses = statuses,
                        users = users,
                        orders = orders,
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
    suspend fun addProduct(
        name: String,
        description: String,
        price: Int,
        stock: Int,
        productPhoto: String?,
        categoryId: Long,
        statusId: Long
    ): Result<ProductDto> {
        return try {
            val result = productRepository.createProduct(
                name = name,
                description = description,
                price = price,
                stock = stock,
                productPhoto = productPhoto,
                categoryId = categoryId,
                statusId = statusId
            )
            if (result.isSuccess) {
                refreshProducts()
                _uiState.update { it.copy(successMessage = "Producto añadido") }

                result.getOrNull()?.let { product ->
                    DataEventBus.notifyProductChange(ProductEvent.Created(product.productId ?: 0L))
                }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateProduct(
        productId: Long,
        name: String,
        description: String,
        price: Int,
        stock: Int,
        productPhoto: String?,
        categoryId: Long,
        statusId: Long
    ): Result<ProductDto> {
        return try {
            val result = productRepository.updateProduct(
                productId = productId,
                name = name,
                description = description,
                price = price,
                stock = stock,
                productPhoto = productPhoto,
                categoryId = categoryId,
                statusId = statusId
            )
            if (result.isSuccess) {
                refreshProducts()
                _uiState.update { it.copy(successMessage = "Producto actualizado") }

                DataEventBus.notifyProductChange(ProductEvent.Updated(productId))
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: Long): Result<Unit> {
        return try {
            val result = productRepository.deleteProduct(productId)
            if (result.isSuccess) {
                refreshProducts()
                _uiState.update { it.copy(successMessage = "Producto eliminado") }

                DataEventBus.notifyProductChange(ProductEvent.Deleted(productId))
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
                val productsResult = productRepository.getAllProducts()
                val products = productsResult.getOrElse { emptyList() }
                _uiState.update { it.copy(products = products) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    // CATEGORÍAS
    suspend fun addCategory(name: String): Result<CategoryDto> {
        return try {
            val result = categoryRepository.createCategory(name)
            if (result.isSuccess) {
                refreshCategories()
                _uiState.update { it.copy(successMessage = "Categoría añadida") }

                result.getOrNull()?.let { category ->
                    DataEventBus.notifyCategoryChange(CategoryEvent.Created(category.categoryId ?: 0L))
                }
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun updateCategory(categoryId: Long, name: String): Result<CategoryDto> {
        return try {
            val result = categoryRepository.updateCategory(categoryId, name)
            if (result.isSuccess) {
                refreshCategories()
                _uiState.update { it.copy(successMessage = "Categoría actualizada") }

                DataEventBus.notifyCategoryChange(CategoryEvent.Updated(categoryId))
            }
            result
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message) }
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: Long): Result<Unit> {
        return try {
            val result = categoryRepository.deleteCategory(categoryId)
            if (result.isSuccess) {
                refreshCategories()
                _uiState.update { it.copy(successMessage = "Categoría eliminada") }

                DataEventBus.notifyCategoryChange(CategoryEvent.Deleted(categoryId))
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
                val categoriesResult = categoryRepository.getAllCategories()
                val categories = categoriesResult.getOrElse { emptyList() }
                _uiState.update { it.copy(categories = categories) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    // REGIONES (sin cambios, ya usan DTOs)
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

    // COMUNAS (sin cambios, ya usan DTOs)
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

    // ÓRDENES (sin cambios)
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
                                val productResult = productRepository.getProductById(detail.productId)
                                productResult.getOrNull()?.let { product ->
                                    productRepository.updateProduct(
                                        productId = product.productId!!,
                                        name = product.name,
                                        description = product.description,
                                        price = product.price,
                                        stock = product.stock + detail.quantity,
                                        productPhoto = product.productPhoto,
                                        categoryId = product.categoryId,
                                        statusId = product.statusId
                                    )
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