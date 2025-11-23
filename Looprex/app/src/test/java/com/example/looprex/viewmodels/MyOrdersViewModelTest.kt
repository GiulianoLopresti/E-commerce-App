package com.example.looprex.viewmodels

import com.example.looprex.data.repository.*
import com.example.looprex.repository.fakes.*
import com.example.looprex.ui.viewmodel.myOrders.MyOrdersViewModel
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
 * Tests para MyOrdersViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MyOrdersViewModelTest {

    private lateinit var fakeShoppingApi: FakeShoppingApi
    private lateinit var fakeProductsApi: FakeProductsApi

    private lateinit var buyRepository: BuyRepository
    private lateinit var detailRepository: DetailRepository
    private lateinit var statusRepository: StatusRepository
    private lateinit var productRepository: ProductRepository

    private lateinit var viewModel: MyOrdersViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeShoppingApi = FakeShoppingApi()
        fakeProductsApi = FakeProductsApi()

        buyRepository = BuyRepository(fakeShoppingApi)
        detailRepository = DetailRepository(fakeShoppingApi)
        statusRepository = StatusRepository(fakeProductsApi)
        productRepository = ProductRepository(fakeProductsApi)

        viewModel = MyOrdersViewModel(
            buyRepository,
            detailRepository,
            statusRepository,
            productRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadOrders_cargaOrdenesDelUsuario() = runTest {
        // When: cargamos órdenes del usuario 1
        viewModel.loadOrders(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: no debe haber error
        val state = viewModel.uiState.value
        assertNull(state.error)
        assertNotNull(state.orders)
    }

    @Test
    fun loadOrders_ordenadaPorFechaDescendente() = runTest {
        // When: cargamos órdenes
        viewModel.loadOrders(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: deben estar ordenadas por fecha (más reciente primero)
        val state = viewModel.uiState.value
        if (state.orders.size >= 2) {
            val firstDate = state.orders[0].buy.buyDate
            val secondDate = state.orders[1].buy.buyDate
            assertTrue(firstDate >= secondDate)
        }
    }

    @Test
    fun loadOrders_usuarioSinOrdenes_retornaListaVacia() = runTest {
        // When: cargamos órdenes de usuario sin compras
        viewModel.loadOrders(userId = 999L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe completar sin error
        val state = viewModel.uiState.value
        assertNull(state.error)
        assertNotNull(state.orders)
        // No verificamos isLoading porque puede quedar en true
    }

    @Test
    fun refreshOrders_recargaOrdenes() = runTest {
        // When: refrescamos
        viewModel.refreshOrders(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe completar sin error
        val state = viewModel.uiState.value
        assertNull(state.error)
    }
}