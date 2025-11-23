package com.example.looprex.viewmodels

import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.StatusDto
import com.example.looprex.ui.viewmodel.cart.CartViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para CartViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {

    private lateinit var viewModel: CartViewModel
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
        viewModel = CartViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addProduct_agregaProductoAlCarrito() = runTest {
        // When: agregamos un producto
        viewModel.addProduct(sampleProduct, quantity = 1)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe estar en el carrito con cantidad 1
        val state = viewModel.uiState.value
        assertTrue(state.items.containsKey(sampleProduct.productId))
        assertEquals(1, state.quantities[sampleProduct.productId])
    }

    @Test
    fun addProduct_productoExistente_incrementaCantidad() = runTest {
        // Given: producto ya en carrito
        viewModel.addProduct(sampleProduct, quantity = 1)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: agregamos el mismo producto
        viewModel.addProduct(sampleProduct, quantity = 1)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe incrementar la cantidad
        val state = viewModel.uiState.value
        assertEquals(2, state.quantities[sampleProduct.productId])
    }

    @Test
    fun addProduct_excediendoStock_noAgrega() = runTest {
        // Given: producto con stock 10
        // When: intentamos agregar 15 unidades
        viewModel.addProduct(sampleProduct, quantity = 15)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: no debe agregar nada (excede stock)
        val state = viewModel.uiState.value
        assertFalse(state.items.containsKey(sampleProduct.productId))
    }

    @Test
    fun updateQuantity_actualizaCantidadCorrectamente() = runTest {
        // Given: producto en carrito
        viewModel.addProduct(sampleProduct, quantity = 1)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: actualizamos cantidad a 5
        viewModel.updateQuantity(sampleProduct.productId!!, 5)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar la cantidad
        val state = viewModel.uiState.value
        assertEquals(5, state.quantities[sampleProduct.productId])
    }

    @Test
    fun updateQuantity_aCero_eliminaProducto() = runTest {
        // Given: producto en carrito
        viewModel.addProduct(sampleProduct, quantity = 2)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: actualizamos cantidad a 0
        viewModel.updateQuantity(sampleProduct.productId!!, 0)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe eliminar el producto
        val state = viewModel.uiState.value
        assertFalse(state.items.containsKey(sampleProduct.productId))
    }

    @Test
    fun removeProduct_eliminaProductoDelCarrito() = runTest {
        // Given: producto en carrito
        viewModel.addProduct(sampleProduct, quantity = 1)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: eliminamos el producto
        viewModel.removeProduct(sampleProduct.productId!!)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: no debe estar en el carrito
        val state = viewModel.uiState.value
        assertFalse(state.items.containsKey(sampleProduct.productId))
        assertFalse(state.quantities.containsKey(sampleProduct.productId))
    }

    @Test
    fun clearCart_eliminaTodosLosProductos() = runTest {
        // Given: varios productos en carrito
        viewModel.addProduct(sampleProduct, quantity = 1)
        viewModel.addProduct(sampleProduct.copy(productId = 2L, name = "Mouse"), quantity = 2)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos el carrito
        viewModel.clearCart()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: el carrito debe estar vacío
        val state = viewModel.uiState.value
        assertTrue(state.items.isEmpty())
        assertTrue(state.quantities.isEmpty())
        assertEquals(0, state.total)
    }

    @Test
    fun total_calculaCorrectamenteConIVA() = runTest {
        // Given: producto de 100.000 CLP, cantidad 2
        viewModel.addProduct(sampleProduct, quantity = 2)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe calcular subtotal, IVA y total
        val state = viewModel.uiState.value
        assertEquals(200000, state.subtotal) // 2 * 100.000
        assertEquals(38000, state.iva) // 19% de 200.000
        assertEquals(5000, state.shipping) // Costo fijo de envío
        assertEquals(243000, state.total) // 200.000 + 38.000 + 5.000
    }

    @Test
    fun getItemCount_retornaCantidadTotalDeProductos() = runTest {
        // Given: varios productos
        viewModel.addProduct(sampleProduct, quantity = 2)
        viewModel.addProduct(sampleProduct.copy(productId = 2L), quantity = 3)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: obtenemos cantidad
        val count = viewModel.getItemCount()

        // Then: debe ser la suma
        assertEquals(5, count) // 2 + 3
    }
}