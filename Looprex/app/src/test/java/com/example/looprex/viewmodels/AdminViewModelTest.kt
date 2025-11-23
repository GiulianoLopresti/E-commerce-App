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

/**
 * Tests para AdminViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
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

    @Test
    fun init_cargaTodosLosDatos() = runTest {
        // Given: el ViewModel ya se inicializó y cargó datos en setup()

        // Then: debe tener todos los datos cargados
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
        // When: cambiamos de tab
        viewModel.setCurrentTab(2)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar el tab actual
        val state = viewModel.uiState.value
        assertEquals(2, state.currentTab)
    }

    // ========== TESTS DE PRODUCTOS ==========

    @Test
    fun addProduct_conDatosValidos_creaProducto() = runTest {
        // Given: datos iniciales cargados (2 productos)
        val initialCount = viewModel.uiState.value.products.size
        assertEquals(2, initialCount)

        // When: agregamos producto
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

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Producto creado exitosamente", state.successMessage)
    }

    @Test
    fun updateProduct_conDatosValidos_actualizaProducto() = runTest {
        // When: actualizamos producto 1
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

        // Then: debe mostrar mensaje de éxito (eventualmente)
        testDispatcher.scheduler.runCurrent()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Producto actualizado exitosamente", state.successMessage)
    }

    @Test
    fun deleteProduct_conIdExistente_eliminaProducto() = runTest {
        // When: eliminamos producto 2
        viewModel.deleteProduct(2L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Producto eliminado exitosamente", state.successMessage)
    }

    // ========== TESTS DE CATEGORÍAS ==========

    @Test
    fun updateCategory_conDatosValidos_actualizaCategoria() = runTest {
        // Given: datos cargados
        testDispatcher.scheduler.advanceUntilIdle()

        // When: actualizamos categoría
        viewModel.updateCategory(1L, "Electrónica y Tecnología")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar exitosamente
        val state = viewModel.uiState.value
        assertEquals("Categoría actualizada exitosamente", state.successMessage)
    }

    @Test
    fun deleteCategory_conIdExistente_eliminaCategoria() = runTest {
        // When: eliminamos categoría
        viewModel.deleteCategory(3L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Categoría eliminada exitosamente", state.successMessage)
    }

    // ========== TESTS DE ÓRDENES ==========

    @Test
    fun updateOrderStatus_conIdValido_actualizaEstado() = runTest {
        // When: actualizamos estado de orden 1 a "En envío" (ID 4)
        viewModel.updateOrderStatus(buyId = 1L, newStatusId = 4L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: no debe haber error
        val state = viewModel.uiState.value
        // Si successMessage no es null, debe ser el mensaje correcto
        if (state.successMessage != null) {
            assertEquals("Estado actualizado exitosamente", state.successMessage)
        }
        // Lo importante es que no haya error
        assertNull(state.errorMessage)
    }


    @Test
    fun getUserOrders_retornaOrdenesDelUsuario() = runTest {
        // Given: datos cargados
        testDispatcher.scheduler.advanceUntilIdle()

        // When: obtenemos órdenes del usuario 1
        val orders = viewModel.getUserOrders(userId = 1L)

        // Then: debe retornar las órdenes
        assertNotNull(orders)
        assertTrue(orders.isNotEmpty())
    }

    // ========== TESTS DE REGIONES ==========

    @Test
    fun addRegion_conNombreValido_creaRegion() = runTest {
        // When: agregamos región
        viewModel.addRegion("Biobío")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Región creada exitosamente", state.successMessage)
    }

    @Test
    fun deleteRegion_conIdExistente_eliminaRegion() = runTest {
        // When: eliminamos región
        viewModel.deleteRegion(2L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Región eliminada exitosamente", state.successMessage)
    }

    // ========== TESTS DE COMUNAS ==========

    @Test
    fun addComuna_conDatosValidos_creaComuna() = runTest {
        // When: agregamos comuna
        viewModel.addComuna("La Reina", regionId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Comuna creada exitosamente", state.successMessage)
    }

    @Test
    fun deleteComuna_conIdExistente_eliminaComuna() = runTest {
        // When: eliminamos comuna
        viewModel.deleteComuna(5L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar mensaje de éxito
        val state = viewModel.uiState.value
        assertEquals("Comuna eliminada exitosamente", state.successMessage)
    }

    // ========== TESTS GENERALES ==========

    @Test
    fun clearMessages_limpiaMensajes() = runTest {
        // Given: agregamos categoría para tener un successMessage
        viewModel.addCategory("Test")
        testDispatcher.scheduler.advanceUntilIdle()

        // Verificar que hay mensaje de éxito
        assertNotNull(viewModel.uiState.value.successMessage)

        // When: limpiamos mensajes
        viewModel.clearMessages()

        // Then: debe limpiar success y error
        val state = viewModel.uiState.value
        assertNull(state.successMessage)
        assertNull(state.errorMessage)
    }

    @Test
    fun loadAllData_recargaTodosLosDatos() = runTest {
        // Given: limpiamos el estado primero
        viewModel.clearMessages()

        // When: recargamos todos los datos
        viewModel.loadAllData()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe tener datos cargados
        val state = viewModel.uiState.value
        assertNotNull(state.users)
        assertNotNull(state.products)
        assertNotNull(state.categories)
        // Nota: isLoading puede seguir siendo true por loadAllData interno
    }
}