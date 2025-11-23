package com.example.looprex.repository

import com.example.looprex.data.repository.ComunaRepository
import com.example.looprex.repository.fakes.FakeGeographyApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para ComunaRepository.
 */
class ComunaRepositoryTest {

    private lateinit var fakeApi: FakeGeographyApi
    private lateinit var repository: ComunaRepository

    @Before
    fun setup() {
        fakeApi = FakeGeographyApi()
        repository = ComunaRepository(fakeApi)
    }

    @Test
    fun getAllComunas_retornaTodasLasComunas() = runTest {
        // When: obtenemos todas las comunas
        val result = repository.getAllComunas()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val comunas = result.getOrNull()
        assertEquals(5, comunas?.size) // 5 comunas pre-cargadas
    }

    @Test
    fun getComunasByRegion_conRegionId_retornaComunasFiltradas() = runTest {
        // Given: ID de región
        val regionId = 1L // Región Metropolitana

        // When: obtenemos comunas por región
        val result = repository.getComunasByRegion(regionId)

        // Then: debe retornar solo comunas de esa región
        assertTrue(result.isSuccess)
        val comunas = result.getOrNull()
        assertEquals(3, comunas?.size)
        assertTrue(comunas?.all { it.region.regionId == regionId } == true)
    }

    @Test
    fun createComuna_conDatosValidos_retornaSuccess() = runTest {
        // Given: datos de nueva comuna
        val comunaName = "La Reina"
        val regionId = 1L

        // When: creamos comuna
        val result = repository.createComuna(comunaName, regionId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        assertEquals(comunaName, result.getOrNull()?.name)
    }

    @Test
    fun deleteComuna_conIdExistente_retornaSuccess() = runTest {
        // Given: comuna existente
        val comunaId = 5L

        // When: eliminamos
        val result = repository.deleteComuna(comunaId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
    }
}