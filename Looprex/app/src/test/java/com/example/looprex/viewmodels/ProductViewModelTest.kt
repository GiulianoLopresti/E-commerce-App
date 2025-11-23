package com.example.looprex.viewmodels

import com.example.looprex.data.repository.CategoryRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.repository.fakes.FakeProductsApi
import com.example.looprex.ui.viewmodel.product.ProductViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para ProductViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProductViewModelTest {

    private lateinit var fakeApi: FakeProductsApi
    private lateinit var productRepository: ProductRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var viewModel: ProductViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeProductsApi()
        productRepository = ProductRepository(fakeApi)
        categoryRepository = CategoryRepository(fakeApi)
        viewModel = ProductViewModel(productRepository, categoryRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_cargaProductosYCategorias() = runTest {
        // When: el ViewModel se inicializa
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe cargar productos y categorías
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.products.size) // 2 productos pre-cargados
        assertEquals(3, state.categories.size) // 3 categorías pre-cargadas
        assertEquals(2, state.filteredProducts.size) // Sin filtro, muestra todos
    }

    @Test
    fun onCategorySelected_filtraProductosCorrectamente() = runTest {
        // Given: datos cargados
        testDispatcher.scheduler.advanceUntilIdle()

        // When: seleccionamos categoría Electrónica (ID 1)
        viewModel.onCategorySelected(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar solo productos de esa categoría
        val state = viewModel.uiState.value
        assertEquals(1L, state.selectedCategoryId)
        assertEquals(2, state.filteredProducts.size) // Los 2 productos son de Electrónica
        assertTrue(state.filteredProducts.all { it.categoryId == 1L })
    }

    @Test
    fun onCategorySelected_conNull_muestraTodos() = runTest {
        // Given: productos filtrados
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onCategorySelected(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos el filtro
        viewModel.onCategorySelected(null)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar todos los productos
        val state = viewModel.uiState.value
        assertNull(state.selectedCategoryId)
        assertEquals(state.products.size, state.filteredProducts.size)
    }

    @Test
    fun onSearchQueryChange_conQuery_filtraCorrectamente() = runTest {
        // Given: datos cargados
        testDispatcher.scheduler.advanceUntilIdle()

        // When: buscamos "Laptop"
        viewModel.onSearchQueryChange("Laptop")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe filtrar productos que coincidan
        val state = viewModel.uiState.value
        assertEquals("Laptop", state.searchQuery)
        assertEquals(1, state.filteredProducts.size)
        assertEquals("Laptop HP", state.filteredProducts.first().name)
    }

    @Test
    fun onSearchQueryChange_conQueryVacio_muestraTodos() = runTest {
        // Given: búsqueda activa
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onSearchQueryChange("Laptop")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos la búsqueda
        viewModel.onSearchQueryChange("")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar todos los productos
        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertEquals(2, state.filteredProducts.size)
    }

    @Test
    fun refreshProducts_recargaDatos() = runTest {
        // Given: datos cargados
        testDispatcher.scheduler.advanceUntilIdle()

        // When: refrescamos
        viewModel.refreshProducts()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe recargar los datos
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.products)
        assertEquals(2, state.products.size)
    }

    @Test
    fun busquedaYCategoria_aplicanFiltrosSimultaneamente() = runTest {
        // Given: datos cargados
        testDispatcher.scheduler.advanceUntilIdle()

        // When: aplicamos categoría Y búsqueda
        viewModel.onCategorySelected(1L)
        viewModel.onSearchQueryChange("Mouse")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe aplicar ambos filtros
        val state = viewModel.uiState.value
        assertEquals(1L, state.selectedCategoryId)
        assertEquals("Mouse", state.searchQuery)
        assertEquals(1, state.filteredProducts.size)
        assertEquals("Mouse Logitech", state.filteredProducts.first().name)
    }
}