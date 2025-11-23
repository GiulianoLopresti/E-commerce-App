package com.example.looprex.repository

import com.example.looprex.data.repository.CategoryRepository
import com.example.looprex.repository.fakes.FakeProductsApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para CategoryRepository.
 */
class CategoryRepositoryTest {

    private lateinit var fakeApi: FakeProductsApi
    private lateinit var repository: CategoryRepository

    @Before
    fun setup() {
        fakeApi = FakeProductsApi()
        repository = CategoryRepository(fakeApi)
    }

    @Test
    fun getAllCategories_retornaTodasLasCategorias() = runTest {
        // When: obtenemos todas las categorías
        val result = repository.getAllCategories()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val categories = result.getOrNull()
        assertEquals(3, categories?.size) // 3 categorías pre-cargadas
    }

    @Test
    fun createCategory_conNombreValido_retornaSuccess() = runTest {
        // Given: nombre de nueva categoría
        val categoryName = "Deportes"

        // When: creamos categoría
        val result = repository.createCategory(categoryName)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        val category = result.getOrNull()
        assertEquals(categoryName, category?.name)
        assertNotNull(category?.categoryId)
    }

    @Test
    fun createCategory_conNombreDuplicado_retornaFailure() = runTest {
        // Given: nombre que ya existe
        val categoryName = "Electrónica" // Ya existe

        // When: intentamos crear
        val result = repository.createCategory(categoryName)

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("La categoría ya existe", result.exceptionOrNull()?.message)
    }

    @Test
    fun updateCategory_conDatosValidos_retornaSuccess() = runTest {
        // Given: categoría existente
        val categoryId = 1L
        val newName = "Electrónica y Tecnología"

        // When: actualizamos
        val result = repository.updateCategory(categoryId, newName)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        assertEquals(newName, result.getOrNull()?.name)
    }

    @Test
    fun deleteCategory_conIdExistente_retornaSuccess() = runTest {
        // Given: categoría existente
        val categoryId = 3L

        // When: eliminamos
        val result = repository.deleteCategory(categoryId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
    }
}