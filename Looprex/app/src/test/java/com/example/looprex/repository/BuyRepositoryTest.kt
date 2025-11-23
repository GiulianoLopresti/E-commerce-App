package com.example.looprex.repository

import com.example.looprex.data.repository.BuyRepository
import com.example.looprex.data.remote.dto.BuyDto
import com.example.looprex.repository.fakes.FakeShoppingApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para BuyRepository.
 */
class BuyRepositoryTest {

    private lateinit var fakeApi: FakeShoppingApi
    private lateinit var repository: BuyRepository

    @Before
    fun setup() {
        fakeApi = FakeShoppingApi()
        repository = BuyRepository(fakeApi)
    }

    @Test
    fun getAllBuys_retornaTodasLasCompras() = runTest {
        // When: obtenemos todas las compras
        val result = repository.getAllBuys()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val buys = result.getOrNull()
        assertEquals(1, buys?.size) // 1 compra pre-cargada
    }

    @Test
    fun getBuyById_conIdExistente_retornaCompra() = runTest {
        // Given: ID de compra existente
        val buyId = 1L

        // When: obtenemos compra
        val result = repository.getBuyById(buyId)

        // Then: debe retornar la compra
        assertTrue(result.isSuccess)
        val buy = result.getOrNull()
        assertEquals(buyId, buy?.buyId)
        assertEquals(600000, buy?.total)
    }

    @Test
    fun getBuysByUser_conUsuarioExistente_retornaComprasDelUsuario() = runTest {
        // Given: ID de usuario con compras
        val userId = 1L

        // When: obtenemos compras por usuario
        val result = repository.getBuysByUser(userId)

        // Then: debe retornar las compras del usuario
        assertTrue(result.isSuccess)
        val buys = result.getOrNull()
        assertEquals(1, buys?.size)
        assertTrue(buys?.all { it.userId == userId } == true)
    }

    @Test
    fun insertBuy_conDatosValidos_retornaSuccessConBuyId() = runTest {
        // Given: datos de nueva compra
        val newBuy = BuyDto(
            buyId = null,
            orderNumber = "", // Se genera automáticamente
            buyDate = System.currentTimeMillis(),
            subtotal = 300000,
            iva = 57000,
            shipping = 3000,
            total = 360000,
            paymentMethod = "Transferencia",
            statusId = 1L,
            addressId = 1L,
            userId = 2L
        )

        // When: insertamos compra
        val result = repository.insertBuy(newBuy)

        // Then: debe ser exitoso y retornar un ID válido
        assertTrue(result.isSuccess)
        val buyId = result.getOrNull()
        assertNotNull(buyId)
        assertTrue(buyId!! > 0)
    }

    @Test
    fun updateBuy_conDatosValidos_retornaSuccess() = runTest {
        // Given: compra existente con nuevo estado
        val buyId = 1L
        val updatedBuy = BuyDto(
            buyId = buyId,
            orderNumber = "ORD-1000",
            buyDate = System.currentTimeMillis(),
            subtotal = 500000,
            iva = 95000,
            shipping = 5000,
            total = 600000,
            paymentMethod = "Tarjeta de Crédito",
            statusId = 4L, // En envío
            addressId = 1L,
            userId = 1L
        )

        // When: actualizamos compra
        val result = repository.updateBuy(buyId, updatedBuy)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        val buy = result.getOrNull()
        assertEquals(4L, buy?.statusId)
    }

    @Test
    fun getBuysByStatus_conStatusExistente_retornaComprasFiltradas() = runTest {
        // Given: status ID
        val statusId = 1L // Pendiente

        // When: obtenemos compras por estado
        val result = repository.getBuysByStatus(statusId)

        // Then: debe retornar compras con ese estado
        assertTrue(result.isSuccess)
        val buys = result.getOrNull()
        assertNotNull(buys)
        assertTrue(buys?.all { it.statusId == statusId } == true)
    }
}