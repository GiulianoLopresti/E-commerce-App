package com.example.looprex.ui.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.remote.dto.*
import com.example.looprex.data.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val users: List<UserDto> = emptyList(),
    val products: List<ProductDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val buys: List<BuyDto> = emptyList(),
    val statuses: List<StatusDto> = emptyList(),
    val regions: List<RegionDto> = emptyList(),
    val comunas: List<ComunaDto> = emptyList(),
    val currentTab: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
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
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState

    init {
        loadAllData()
    }

    fun setCurrentTab(tab: Int) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    // Método público: Limpia mensajes y recarga datos
    fun loadAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val usersResult = userRepository.getAllUsers()
                val productsResult = productRepository.getAllProducts()
                val categoriesResult = categoryRepository.getAllCategories()
                val buysResult = buyRepository.getAllBuys()
                val statusesResult = statusRepository.getAllStatuses()
                val regionsResult = regionRepository.getAllRegions()
                val comunasResult = comunaRepository.getAllComunas()

                _uiState.update {
                    it.copy(
                        users = usersResult.getOrElse { emptyList() },
                        products = productsResult.getOrElse { emptyList() },
                        categories = categoriesResult.getOrElse { emptyList() },
                        buys = buysResult.getOrElse { emptyList() },
                        statuses = statusesResult.getOrElse { emptyList() },
                        regions = regionsResult.getOrElse { emptyList() },
                        comunas = comunasResult.getOrElse { emptyList() },
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al cargar datos: ${e.message}"
                    )
                }
            }
        }
    }
    private suspend fun reloadDataOnly() {
        val usersResult = userRepository.getAllUsers()
        val productsResult = productRepository.getAllProducts()
        val categoriesResult = categoryRepository.getAllCategories()
        val buysResult = buyRepository.getAllBuys()
        val statusesResult = statusRepository.getAllStatuses()
        val regionsResult = regionRepository.getAllRegions()
        val comunasResult = comunaRepository.getAllComunas()

        _uiState.update { currentState ->
            currentState.copy(
                users = usersResult.getOrElse { emptyList() },
                products = productsResult.getOrElse { emptyList() },
                categories = categoriesResult.getOrElse { emptyList() },
                buys = buysResult.getOrElse { emptyList() },
                statuses = statusesResult.getOrElse { emptyList() },
                regions = regionsResult.getOrElse { emptyList() },
                comunas = comunasResult.getOrElse { emptyList() },
                isLoading = false
                // NO se especifican successMessage ni errorMessage, se preservan
            )
        }
    }

    // ==================== PRODUCTS ====================

    fun addProduct(
        name: String,
        description: String,
        price: Int,
        stock: Int,
        productPhoto: String?,
        categoryId: Long,
        statusId: Long
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Producto creado exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al crear producto"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateProduct(
        productId: Long,
        name: String,
        description: String,
        price: Int,
        stock: Int,
        productPhoto: String?,
        categoryId: Long,
        statusId: Long
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Producto actualizado exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar producto"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = productRepository.deleteProduct(productId)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Producto eliminado exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar producto"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    // ==================== CATEGORIES ====================

    fun addCategory(name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = categoryRepository.createCategory(name)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Categoría creada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al crear categoría"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateCategory(categoryId: Long, name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = categoryRepository.updateCategory(categoryId, name)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Categoría actualizada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar categoría"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = categoryRepository.deleteCategory(categoryId)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Categoría eliminada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar categoría"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    // ==================== ORDERS ====================

    suspend fun getUserOrders(userId: Long): List<BuyDto> {
        return try {
            val result = buyRepository.getBuysByUser(userId)
            result.getOrElse { emptyList() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getOrderDetails(buyId: Long): List<DetailDto> {
        return try {
            val result = detailRepository.getDetailsByBuy(buyId)
            result.getOrElse { emptyList() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUserAddress(userId: Long): AddressDto? {
        return try {
            val result = addressRepository.getAddressesByUserId(userId)
            result.getOrNull()?.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    fun updateOrderStatus(buyId: Long, newStatusId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val buyResult = buyRepository.getBuyById(buyId)
                val buy = buyResult.getOrNull()

                if (buy != null) {
                    val updatedBuy = BuyDto(
                        buyId = buy.buyId,
                        orderNumber = buy.orderNumber,
                        buyDate = buy.buyDate,
                        subtotal = buy.subtotal,
                        iva = buy.iva,
                        shipping = buy.shipping,
                        total = buy.total,
                        paymentMethod = buy.paymentMethod,
                        statusId = newStatusId,
                        addressId = buy.addressId,
                        userId = buy.userId
                    )

                    val result = buyRepository.updateBuy(buyId, updatedBuy)

                    if (result.isSuccess) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Estado actualizado exitosamente"
                            )
                        }
                        reloadDataOnly()
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Error al actualizar estado"
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Compra no encontrada"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    // ==================== REGIONS ====================

    fun addRegion(name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = regionRepository.createRegion(name)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Región creada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al crear región"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateRegion(regionId: Long, name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = regionRepository.updateRegion(regionId, name)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Región actualizada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar región"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteRegion(regionId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = regionRepository.deleteRegion(regionId)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Región eliminada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar región"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    // ==================== COMUNAS ====================

    fun addComuna(name: String, regionId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = comunaRepository.createComuna(name, regionId)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Comuna creada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al crear comuna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateComuna(comunaId: Long, name: String, regionId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = comunaRepository.updateComuna(comunaId, name, regionId)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Comuna actualizada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al actualizar comuna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteComuna(comunaId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val result = comunaRepository.deleteComuna(comunaId)

                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Comuna eliminada exitosamente"
                        )
                    }
                    reloadDataOnly()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Error al eliminar comuna"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }
}