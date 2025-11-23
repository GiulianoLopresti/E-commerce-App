package com.example.looprex.viewmodels

import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.StatusDto
import com.example.looprex.data.repository.*
import com.example.looprex.repository.fakes.*
import com.example.looprex.ui.viewmodel.checkout.CheckoutViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.RobolectricTestRunner

/**
 * Tests para CheckoutViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CheckoutViewModelTest {

    private lateinit var fakeUsersApi: FakeUsersApi
    private lateinit var fakeGeographyApi: FakeGeographyApi
    private lateinit var fakeShoppingApi: FakeShoppingApi
    private lateinit var fakeProductsApi: FakeProductsApi

    private lateinit var userRepository: UserRepository
    private lateinit var addressRepository: AddressRepository
    private lateinit var buyRepository: BuyRepository
    private lateinit var detailRepository: DetailRepository
    private lateinit var productRepository: ProductRepository

    private lateinit var viewModel: CheckoutViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val sampleProduct = ProductDto(
        productId = 1L,
        name = "Laptop HP",
        description = "Laptop test",
        price = 100000,
        stock = 10,
        productPhoto = null,
        categoryId = 1L,
        statusId = 1L,
        category = CategoryDto(1L, "Electrónica"),
        status = StatusDto(1L, "Activo")
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeUsersApi = FakeUsersApi()
        fakeGeographyApi = FakeGeographyApi()
        fakeShoppingApi = FakeShoppingApi()
        fakeProductsApi = FakeProductsApi()

        userRepository = UserRepository(fakeUsersApi)
        addressRepository = AddressRepository(fakeGeographyApi)
        buyRepository = BuyRepository(fakeShoppingApi)
        detailRepository = DetailRepository(fakeShoppingApi)
        productRepository = ProductRepository(fakeProductsApi)

        viewModel = CheckoutViewModel(
            userRepository,
            addressRepository,
            buyRepository,
            detailRepository,
            productRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadUserData_cargaUsuarioYDireccion() = runTest {
        // When: cargamos datos de usuario 1 (admin con dirección)
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe cargar usuario y dirección
        val state = viewModel.uiState.value
        assertNotNull(state.user)
        assertEquals("admin@looprex.cl", state.user?.email)
        assertNotNull(state.address)
    }

    @Test
    fun loadUserData_sinDireccion_agregaAMissingData() = runTest {
        // Given: usuario 2 sin dirección
        // When: cargamos datos
        viewModel.loadUserData(userId = 2L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe indicar que falta dirección
        val state = viewModel.uiState.value
        assertTrue(state.missingData.contains("Dirección"))
    }

    @Test
    fun selectPaymentMethod_actualizaMetodoDePago() = runTest {
        // When: seleccionamos método de pago
        viewModel.selectPaymentMethod("Tarjeta de Crédito")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar
        val state = viewModel.uiState.value
        assertEquals("Tarjeta de Crédito", state.selectedPaymentMethod)
    }

    @Test
    fun placeOrder_sinUsuario_retornaError() = runTest {
        // Given: sin cargar usuario
        val cartItems = mapOf(1L to sampleProduct)
        val quantities = mapOf(1L to 2)

        // When: intentamos realizar orden
        viewModel.placeOrder(cartItems, quantities, 200000, 38000, 5000, 243000)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.uiState.value
        assertFalse(state.success)
        assertEquals("Usuario no encontrado", state.errorMsg)
    }

    @Test
    fun placeOrder_conCarritoVacio_retornaError() = runTest {
        // Given: usuario cargado pero carrito vacío
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val emptyCart = emptyMap<Long, ProductDto>()
        val emptyQuantities = emptyMap<Long, Int>()

        // When: intentamos realizar orden
        viewModel.placeOrder(emptyCart, emptyQuantities, 0, 0, 0, 0)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.uiState.value
        assertFalse(state.success)
        assertEquals("El carrito está vacío", state.errorMsg)
    }

    @Test
    fun placeOrder_conStockInsuficiente_retornaError() = runTest {
        // Given: usuario cargado
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Producto con stock 10, pero intentamos comprar 15
        val cartItems = mapOf(1L to sampleProduct)
        val quantities = mapOf(1L to 15)

        // When: intentamos realizar orden
        viewModel.placeOrder(cartItems, quantities, 1500000, 285000, 5000, 1790000)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar por stock insuficiente
        val state = viewModel.uiState.value
        assertFalse(state.success)
        assertNotNull(state.errorMsg)
        assertTrue(state.errorMsg?.contains("stock") == true || state.errorMsg?.contains("Stock") == true)
    }

    @Test
    fun clearCheckoutResult_limpiaEstado() = runTest {
        // Given: orden exitosa
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val cartItems = mapOf(1L to sampleProduct)
        val quantities = mapOf(1L to 2)
        viewModel.placeOrder(cartItems, quantities, 200000, 38000, 5000, 243000)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos resultado
        viewModel.clearCheckoutResult()

        // Then: debe limpiar success y error
        val state = viewModel.uiState.value
        assertFalse(state.success)
        assertNull(state.errorMsg)
        assertNull(state.orderNumber)
    }
}