package com.example.looprex.repository

import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.repository.fakes.FakeProductsApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para ProductRepository.
 */
class ProductRepositoryTest {

    private lateinit var fakeApi: FakeProductsApi
    private lateinit var repository: ProductRepository

    @Before
    fun setup() {
        fakeApi = FakeProductsApi()
        repository = ProductRepository(fakeApi)
    }

    @Test
    fun getAllProducts_retornaTodosLosProductos() = runTest {
        // When: obtenemos todos los productos
        val result = repository.getAllProducts()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val products = result.getOrNull()
        assertNotNull(products)
        assertEquals(2, products?.size)
    }

    @Test
    fun getProductById_conIdExistente_retornaProducto() = runTest {
        // Given: ID de producto existente
        val productId = 1L

        // When: obtenemos producto
        val result = repository.getProductById(productId)

        // Then: debe retornar el producto
        assertTrue(result.isSuccess)
        val product = result.getOrNull()
        assertEquals("Laptop HP", product?.name)
    }

    @Test
    fun getProductById_conIdNoExistente_retornaFailure() = runTest {
        // Given: ID que no existe
        val productId = 999L

        // When: obtenemos producto
        val result = repository.getProductById(productId)

        // Then: debe fallar
        assertTrue(result.isFailure)
    }

    @Test
    fun searchProducts_conQueryValido_retornaProductosFiltrados() = runTest {
        // Given: query que coincide
        val query = "Laptop"

        // When: buscamos
        val result = repository.searchProducts(query)

        // Then: debe retornar productos coincidentes
        assertTrue(result.isSuccess)
        val products = result.getOrNull()
        assertEquals(1, products?.size)
        assertEquals("Laptop HP", products?.first()?.name)
    }

    @Test
    fun createProduct_conDatosValidos_retornaSuccess() = runTest {
        // Given: datos de nuevo producto
        val name = "Teclado Mecánico"
        val description = "Teclado RGB"
        val price = 80000
        val stock = 20
        val categoryId = 1L
        val statusId = 1L

        // When: creamos producto
        val result = repository.createProduct(
            name = name,
            description = description,
            price = price,
            stock = stock,
            productPhoto = null,
            categoryId = categoryId,
            statusId = statusId
        )

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        val product = result.getOrNull()
        assertEquals(name, product?.name)
        assertNotNull(product?.productId)
    }

    @Test
    fun deleteProduct_conIdExistente_retornaSuccess() = runTest {
        // Given: producto existente
        val productId = 2L

        // When: eliminamos
        val result = repository.deleteProduct(productId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)

        // Verificar que se eliminó
        val getResult = repository.getProductById(productId)
        assertTrue(getResult.isFailure)
    }
}