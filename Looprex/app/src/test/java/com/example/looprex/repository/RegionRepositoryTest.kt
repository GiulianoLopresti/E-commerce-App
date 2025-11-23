package com.example.looprex.repository

import com.example.looprex.data.repository.RegionRepository
import com.example.looprex.repository.fakes.FakeGeographyApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para RegionRepository.
 */
class RegionRepositoryTest {

    private lateinit var fakeApi: FakeGeographyApi
    private lateinit var repository: RegionRepository

    @Before
    fun setup() {
        fakeApi = FakeGeographyApi()
        repository = RegionRepository(fakeApi)
    }

    @Test
    fun getAllRegions_retornaTodasLasRegiones() = runTest {
        // When: obtenemos todas las regiones
        val result = repository.getAllRegions()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val regions = result.getOrNull()
        assertEquals(2, regions?.size) // 2 regiones pre-cargadas
    }

    @Test
    fun getRegionById_conIdExistente_retornaRegion() = runTest {
        // Given: ID de región existente
        val regionId = 1L

        // When: obtenemos región
        val result = repository.getRegionById(regionId)

        // Then: debe retornar la región
        assertTrue(result.isSuccess)
        assertEquals("Región Metropolitana", result.getOrNull()?.name)
    }

    @Test
    fun createRegion_conNombreValido_retornaSuccess() = runTest {
        // Given: nombre de nueva región
        val regionName = "Biobío"

        // When: creamos región
        val result = repository.createRegion(regionName)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        assertEquals(regionName, result.getOrNull()?.name)
    }

    @Test
    fun deleteRegion_conIdExistente_retornaSuccess() = runTest {
        // Given: región existente
        val regionId = 2L

        // When: eliminamos
        val result = repository.deleteRegion(regionId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
    }
}