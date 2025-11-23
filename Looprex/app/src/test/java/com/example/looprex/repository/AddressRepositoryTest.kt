package com.example.looprex.repository

import com.example.looprex.data.repository.AddressRepository
import com.example.looprex.repository.fakes.FakeGeographyApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para AddressRepository.
 */
class AddressRepositoryTest {

    private lateinit var fakeApi: FakeGeographyApi
    private lateinit var repository: AddressRepository

    @Before
    fun setup() {
        fakeApi = FakeGeographyApi()
        repository = AddressRepository(fakeApi)
    }

    @Test
    fun getAllAddresses_retornaTodasLasDirecciones() = runTest {
        // When: obtenemos todas las direcciones
        val result = repository.getAllAddresses()

        // Then: debe retornar la lista
        assertTrue(result.isSuccess)
        val addresses = result.getOrNull()
        assertEquals(1, addresses?.size) // 1 dirección pre-cargada
    }

    @Test
    fun getAddressesByUserId_conUsuarioExistente_retornaDireccionesDelUsuario() = runTest {
        // Given: ID de usuario con direcciones
        val userId = 1L

        // When: obtenemos direcciones por usuario
        val result = repository.getAddressesByUserId(userId)

        // Then: debe retornar las direcciones del usuario
        assertTrue(result.isSuccess)
        val addresses = result.getOrNull()
        assertEquals(1, addresses?.size)
        assertTrue(addresses?.all { it.userId == userId } == true)
    }

    @Test
    fun createAddress_conDatosValidos_retornaSuccess() = runTest {
        // Given: datos de nueva dirección
        val street = "Av. Libertador Bernardo O'Higgins"
        val number = "3363"
        val userId = 2L
        val comunaId = 1L // Santiago

        // When: creamos dirección
        val result = repository.createAddress(street, number, userId, comunaId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        val address = result.getOrNull()
        assertEquals(street, address?.street)
        assertEquals(number, address?.number)
        assertEquals(userId, address?.userId)
        assertNotNull(address?.addressId)
    }

    @Test
    fun updateAddress_conDatosValidos_retornaSuccess() = runTest {
        // Given: dirección existente y nuevos datos
        val addressId = 1L
        val newStreet = "Av. Apoquindo"
        val newNumber = "4500"
        val newComunaId = 3L // Las Condes

        // When: actualizamos dirección
        val result = repository.updateAddress(addressId, newStreet, newNumber, newComunaId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
        val address = result.getOrNull()
        assertEquals(newStreet, address?.street)
        assertEquals(newNumber, address?.number)
    }

    @Test
    fun deleteAddress_conIdExistente_retornaSuccess() = runTest {
        // Given: dirección existente
        val addressId = 1L

        // When: eliminamos
        val result = repository.deleteAddress(addressId)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)
    }
}