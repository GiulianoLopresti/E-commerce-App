package com.example.looprex.repository

import com.example.looprex.data.repository.StatusRepository
import com.example.looprex.repository.fakes.FakeProductsApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para StatusRepository.
 */
class StatusRepositoryTest {

    private lateinit var fakeApi: FakeProductsApi
    private lateinit var repository: StatusRepository

    @Before
    fun setup() {
        fakeApi = FakeProductsApi()
        repository = StatusRepository(fakeApi)
    }

    @Test
    fun getAllStatuses_retornaTodosLosEstados() = runTest {
        // When: obtenemos todos los estados
        val result = repository.getAllStatuses()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val statuses = result.getOrNull()
        assertEquals(5, statuses?.size) // 5 estados pre-cargados
    }

    @Test
    fun getStatusById_conIdExistente_retornaStatus() = runTest {
        // Given: ID de estado existente
        val statusId = 1L

        // When: obtenemos estado
        val result = repository.getStatusById(statusId)

        // Then: debe retornar el estado
        assertTrue(result.isSuccess)
        val status = result.getOrNull()
        assertEquals("Activo", status?.name)
    }

    @Test
    fun getStatusById_conIdNoExistente_retornaFailure() = runTest {
        // Given: ID que no existe
        val statusId = 999L

        // When: obtenemos estado
        val result = repository.getStatusById(statusId)

        // Then: debe fallar
        assertTrue(result.isFailure)
    }
}