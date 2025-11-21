package com.example.looprex.ui.viewmodel.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.repository.CategoryRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.utils.DataEventBus
import com.example.looprex.utils.ProductEvent
import com.example.looprex.utils.CategoryEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<ProductDto> = emptyList(),
    val filteredProducts: List<ProductDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val selectedCategoryId: Long? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

class ProductViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState

    init {
        loadData()
        observeDataChanges()
    }

    private fun observeDataChanges() {
        // Escuchar cambios en productos
        viewModelScope.launch {
            DataEventBus.productEvents.collect { event ->
                when (event) {
                    is ProductEvent.Created,
                    is ProductEvent.Updated,
                    is ProductEvent.Deleted,
                    is ProductEvent.RefreshAll -> {
                        refreshDataSilently()
                    }
                }
            }
        }

        // Escuchar cambios en categorías
        viewModelScope.launch {
            DataEventBus.categoryEvents.collect { event ->
                when (event) {
                    is CategoryEvent.Created,
                    is CategoryEvent.Updated,
                    is CategoryEvent.Deleted,
                    is CategoryEvent.RefreshAll -> {
                        refreshDataSilently()
                    }
                }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val categoriesResult = categoryRepository.getAllCategories()
                val categories = categoriesResult.getOrElse { emptyList() }

                val productsResult = productRepository.getAllProducts()
                val products = productsResult.getOrElse { emptyList() }

                _uiState.update {
                    it.copy(
                        categories = categories,
                        products = products,
                        filteredProducts = products,
                        isLoading = false
                    )
                }

                applyFilters()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar productos: ${e.message}"
                    )
                }
            }
        }
    }

    fun refreshDataSilently() {
        viewModelScope.launch {
            try {
                val categoriesResult = categoryRepository.getAllCategories()
                val categories = categoriesResult.getOrElse { emptyList() }

                val productsResult = productRepository.getAllProducts()
                val products = productsResult.getOrElse { emptyList() }

                _uiState.update {
                    it.copy(
                        categories = categories,
                        products = products
                    )
                }

                // Re-aplicar filtros para actualizar la lista filtrada
                applyFilters()

            } catch (e: Exception) {
                // Silencioso, no muestra error
            }
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        applyFilters()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        var filtered = state.products

        // Filtrar por categoría
        if (state.selectedCategoryId != null) {
            filtered = filtered.filter { it.categoryId == state.selectedCategoryId }
        }

        // Filtrar por búsqueda
        if (state.searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(state.searchQuery, ignoreCase = true) ||
                        it.description.contains(state.searchQuery, ignoreCase = true)
            }
        }

        _uiState.update { it.copy(filteredProducts = filtered) }
    }

    fun refreshProducts() {
        loadData()
    }
}