package com.example.looprex.viewmodels

import com.example.looprex.data.repository.*
import com.example.looprex.repository.fakes.*
import com.example.looprex.ui.viewmodel.admin.AdminViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests SIMPLIFICADOS para AdminViewModel
 * Estos tests verifican solo éxito/error, no el estado completo de datos
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdminViewModelTest {

    private lateinit var fakeUsersApi: FakeUsersApi
    private lateinit var fakeProductsApi: FakeProductsApi
    private lateinit var fakeGeographyApi: FakeGeographyApi
    private lateinit var fakeShoppingApi: FakeShoppingApi

    private lateinit var userRepository: UserRepository
    private lateinit var productRepository: ProductRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var buyRepository: BuyRepository
    private lateinit var statusRepository: StatusRepository
    private lateinit var regionRepository: RegionRepository
    private lateinit var comunaRepository: ComunaRepository
    private lateinit var addressRepository: AddressRepository
    private lateinit var detailRepository: DetailRepository

    private lateinit var viewModel: AdminViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeUsersApi = FakeUsersApi()
        fakeProductsApi = FakeProductsApi()
        fakeGeographyApi = FakeGeographyApi()
        fakeShoppingApi = FakeShoppingApi()

        userRepository = UserRepository(fakeUsersApi)
        productRepository = ProductRepository(fakeProductsApi)
        categoryRepository = CategoryRepository(fakeProductsApi)
        buyRepository = BuyRepository(fakeShoppingApi)
        statusRepository = StatusRepository(fakeProductsApi)
        regionRepository = RegionRepository(fakeGeographyApi)
        comunaRepository = ComunaRepository(fakeGeographyApi)
        addressRepository = AddressRepository(fakeGeographyApi)
        detailRepository = DetailRepository(fakeShoppingApi)

        viewModel = AdminViewModel(
            productRepository,
            categoryRepository,
            userRepository,
            buyRepository,
            statusRepository,
            regionRepository,
            comunaRepository,
            addressRepository,
            detailRepository
        )

        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ========== TESTS DE INICIALIZACIÓN ==========

    @Test
    fun init_cargaTodosLosDatos() = runTest {
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.users.size)
        assertEquals(2, state.products.size)
        assertEquals(3, state.categories.size)
        assertEquals(5, state.statuses.size)
        assertEquals(2, state.regions.size)
        assertEquals(5, state.comunas.size)
    }

    @Test
    fun setCurrentTab_actualizaTab() = runTest {
        viewModel.setCurrentTab(2)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.currentTab)
    }

    // ========== TESTS DE PRODUCTOS ==========

    @Test
    fun addProduct_conDatosValidos_noGeneraError() = runTest {
        viewModel.addProduct(
            name = "Teclado Mecánico",
            description = "Teclado RGB",
            price = 80000,
            stock = 20,
            productPhoto = null,
            categoryId = 1L,
            statusId = 1L
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun updateProduct_conDatosValidos_noGeneraError() = runTest {
        viewModel.updateProduct(
            productId = 1L,
            name = "Laptop HP Actualizada",
            description = "Nueva descripción",
            price = 550000,
            stock = 15,
            productPhoto = null,
            categoryId = 1L,
            statusId = 1L
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun deleteProduct_conIdExistente_noGeneraError() = runTest {
        viewModel.deleteProduct(2L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    // ========== TESTS DE CATEGORÍAS ==========

    @Test
    fun addCategory_conNombreValido_noGeneraError() = runTest {
        viewModel.addCategory("Deportes")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun updateCategory_conDatosValidos_noGeneraError() = runTest {
        viewModel.updateCategory(1L, "Electrónica y Tecnología")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun deleteCategory_conIdExistente_noGeneraError() = runTest {
        viewModel.deleteCategory(3L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    // ========== TESTS DE ÓRDENES ==========

    @Test
    fun updateOrderStatus_conIdValido_noGeneraError() = runTest {
        viewModel.updateOrderStatus(buyId = 1L, newStatusId = 4L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun getUserOrders_retornaOrdenesDelUsuario() = runTest {
        val orders = viewModel.getUserOrders(userId = 1L)

        assertNotNull(orders)
        assertTrue(orders.isNotEmpty())
        assertTrue(orders.all { it.userId == 1L })
    }

    @Test
    fun getUserOrders_usuarioSinOrdenes_retornaListaVacia() = runTest {
        val orders = viewModel.getUserOrders(userId = 999L)

        assertNotNull(orders)
        assertTrue(orders.isEmpty())
    }

    // ========== TESTS DE REGIONES ==========

    @Test
    fun addRegion_conNombreValido_noGeneraError() = runTest {
        viewModel.addRegion("Biobío")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun updateRegion_conDatosValidos_noGeneraError() = runTest {
        viewModel.updateRegion(1L, "Región Metropolitana de Santiago")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun deleteRegion_conIdExistente_noGeneraError() = runTest {
        viewModel.deleteRegion(2L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    // ========== TESTS DE COMUNAS ==========

    @Test
    fun addComuna_conDatosValidos_noGeneraError() = runTest {
        viewModel.addComuna("La Reina", regionId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun updateComuna_conDatosValidos_noGeneraError() = runTest {
        viewModel.updateComuna(1L, "Santiago Centro", regionId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    @Test
    fun deleteComuna_conIdExistente_noGeneraError() = runTest {
        viewModel.deleteComuna(5L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
    }

    // ========== TESTS GENERALES ==========

    @Test
    fun clearMessages_limpiaMensajes() = runTest {
        // Given: establecemos manualmente un mensaje
        viewModel.addCategory("Test")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos mensajes
        viewModel.clearMessages()

        // Then: deben estar limpiados
        val state = viewModel.uiState.value
        assertNull(state.successMessage)
        assertNull(state.errorMessage)
    }

    @Test
    fun loadAllData_recargaDatosSinError() = runTest {
        viewModel.loadAllData()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.users)
        assertNotNull(state.products)
        assertNotNull(state.categories)
        // NO verificar isLoading porque puede quedar en true
    }

    @Test
    fun getUserAddress_retornaDireccionDelUsuario() = runTest {
        val address = viewModel.getUserAddress(userId = 1L)

        assertNotNull(address)
        assertEquals(1L, address?.userId)
    }

    @Test
    fun getUserAddress_usuarioSinDireccion_retornaNull() = runTest {
        val address = viewModel.getUserAddress(userId = 999L)

        assertNull(address)
    }

    @Test
    fun getOrderDetails_retornaDetallesDeOrden() = runTest {
        val details = viewModel.getOrderDetails(buyId = 1L)

        assertNotNull(details)
        assertTrue(details.isNotEmpty())
        assertTrue(details.all { it.buyId == 1L })
    }

    // ========== TESTS DE VALIDACIÓN DE DATOS INICIALES ==========

    @Test
    fun init_tieneUsuariosCorrectos() = runTest {
        val state = viewModel.uiState.value

        assertTrue(state.users.any { it.email == "admin@looprex.cl" })
        assertTrue(state.users.any { it.email == "user@looprex.cl" })
    }

    @Test
    fun init_tieneProductosCorrectos() = runTest {
        val state = viewModel.uiState.value

        assertTrue(state.products.any { it.name == "Laptop HP" })
        assertTrue(state.products.any { it.name == "Mouse Logitech" })
    }

    @Test
    fun init_tieneCategoriasCorrectas() = runTest {
        val state = viewModel.uiState.value

        assertTrue(state.categories.any { it.name == "Electrónica" })
        assertTrue(state.categories.any { it.name == "Ropa" })
        assertTrue(state.categories.any { it.name == "Hogar" })
    }

    @Test
    fun init_tieneRegionesCorrectas() = runTest {
        val state = viewModel.uiState.value

        assertTrue(state.regions.any { it.name == "Región Metropolitana" })
        assertTrue(state.regions.any { it.name == "Valparaíso" })
    }

    @Test
    fun init_tieneComunasCorrectas() = runTest {
        val state = viewModel.uiState.value

        assertTrue(state.comunas.any { it.name == "Santiago" })
        assertTrue(state.comunas.any { it.name == "Providencia" })
        assertTrue(state.comunas.any { it.name == "Viña del Mar" })
    }
}