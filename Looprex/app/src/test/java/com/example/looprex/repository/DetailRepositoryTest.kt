package com.example.looprex.repository

import com.example.looprex.data.repository.DetailRepository
import com.example.looprex.data.remote.dto.DetailDto
import com.example.looprex.repository.fakes.FakeShoppingApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para DetailRepository.
 */
class DetailRepositoryTest {

    private lateinit var fakeApi: FakeShoppingApi
    private lateinit var repository: DetailRepository

    @Before
    fun setup() {
        fakeApi = FakeShoppingApi()
        repository = DetailRepository(fakeApi)
    }

    @Test
    fun getAllDetails_retornaTodosLosDetalles() = runTest {
        // When: obtenemos todos los detalles
        val result = repository.getAllDetails()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val details = result.getOrNull()
        assertEquals(1, details?.size) // 1 detalle pre-cargado
    }

    @Test
    fun getDetailsByBuy_conCompraExistente_retornaDetallesDeLaCompra() = runTest {
        // Given: ID de compra con detalles
        val buyId = 1L

        // When: obtenemos detalles por compra
        val result = repository.getDetailsByBuy(buyId)

        // Then: debe retornar los detalles de esa compra
        assertTrue(result.isSuccess)
        val details = result.getOrNull()
        assertEquals(1, details?.size)
        assertTrue(details?.all { it.buyId == buyId } == true)
    }

    @Test
    fun insertDetail_conDatosValidos_retornaSuccessConDetailId() = runTest {
        // Given: datos de nuevo detalle
        val newDetail = DetailDto(
            detailId = null,
            buyId = 1L,
            productId = 2L,
            quantity = 2,
            unitPrice = 25000,
            subtotal = 50000
        )

        // When: insertamos detalle
        val result = repository.insertDetail(newDetail)

        // Then: debe ser exitoso y retornar un ID válido
        assertTrue(result.isSuccess)
        val detailId = result.getOrNull()
        assertNotNull(detailId)
        assertTrue(detailId!! > 0)
    }

    @Test
    fun getDetailsByProduct_conProductoExistente_retornaDetallesDelProducto() = runTest {
        // Given: ID de producto
        val productId = 1L

        // When: obtenemos detalles por producto
        val result = repository.getDetailsByProduct(productId)

        // Then: debe retornar detalles de ese producto
        assertTrue(result.isSuccess)
        val details = result.getOrNull()
        assertNotNull(details)
        assertTrue(details?.all { it.productId == productId } == true)
    }

    @Test
    fun updateDetail_conDatosValidos_retornaSuccess() = runTest {
        // Given: detalle existente con nueva cantidad
        val detailId = 1L
        val updatedDetail = DetailDto(
            detailId = detailId,
            buyId = 1L,
            productId = 1L,
            quantity = 3, // Cambio de cantidad
            unitPrice = 500000,
            subtotal = 1500000
        )

        // When: actualizamos detalle
        val result = repository.updateDetail(detailId, updatedDetail)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        val detail = result.getOrNull()
        assertEquals(3, detail?.quantity)
        assertEquals(1500000, detail?.subtotal)
    }

    @Test
    fun deleteDetail_conIdExistente_retornaSuccess() = runTest {
        // Given: detalle existente
        val detailId = 1L

        // When: eliminamos
        val result = repository.deleteDetail(detailId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
    }
}