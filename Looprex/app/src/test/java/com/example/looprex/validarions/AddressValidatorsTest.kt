package com.example.looprex.validarions

import com.example.looprex.domain.validations.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests para validadores de dirección.
 */
class AddressValidatorsTest {

    // ========== TESTS DE CALLE ==========

    @Test
    fun validateStreet_conCalleValida_retornaNull() {
        // Given: calle válida
        val street = "Av. Providencia"

        // When: validamos
        val result = validateStreet(street)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateStreet_conCalleVacia_retornaError() {
        // Given: calle vacía
        val street = ""

        // When: validamos
        val result = validateStreet(street)

        // Then: debe retornar error
        assertEquals("La calle es obligatoria", result)
    }

    @Test
    fun validateStreet_conMenosDe3Caracteres_retornaError() {
        // Given: calle con 2 caracteres
        val street = "Ab"

        // When: validamos
        val result = validateStreet(street)

        // Then: debe retornar error
        assertEquals("Mínimo 3 caracteres", result)
    }

    @Test
    fun validateStreet_conSoloEspacios_retornaError() {
        // Given: calle con solo espacios
        val street = "   "

        // When: validamos
        val result = validateStreet(street)

        // Then: debe retornar error
        assertEquals("La calle es obligatoria", result)
    }

    // ========== TESTS DE NÚMERO ==========

    @Test
    fun validateNumber_conNumeroValido_retornaNull() {
        // Given: número válido
        val number = "1234"

        // When: validamos
        val result = validateNumber(number)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateNumber_conNumeroAlfanumerico_retornaNull() {
        // Given: número alfanumérico (ej: "123-A")
        val number = "123-A"

        // When: validamos
        val result = validateNumber(number)

        // Then: no debe haber error (se permite)
        assertNull(result)
    }

    @Test
    fun validateNumber_conNumeroVacio_retornaError() {
        // Given: número vacío
        val number = ""

        // When: validamos
        val result = validateNumber(number)

        // Then: debe retornar error
        assertEquals("El número es obligatorio", result)
    }

    @Test
    fun validateNumber_conSoloEspacios_retornaError() {
        // Given: número con solo espacios
        val number = "   "

        // When: validamos
        val result = validateNumber(number)

        // Then: debe retornar error
        assertEquals("El número es obligatorio", result)
    }

    // ========== TESTS DE COMUNA ==========

    @Test
    fun validateComuna_conComunaSeleccionada_retornaNull() {
        // Given: ID de comuna válido
        val comunaId = 1L

        // When: validamos
        val result = validateComuna(comunaId)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateComuna_conComunaNull_retornaError() {
        // Given: comuna null (no seleccionada)
        val comunaId: Long? = null

        // When: validamos
        val result = validateComuna(comunaId)

        // Then: debe retornar error
        assertEquals("Selecciona una comuna", result)
    }

    @Test
    fun validateComuna_conComunaCero_retornaError() {
        // Given: comuna ID 0 (valor inicial)
        val comunaId = 0L

        // When: validamos
        val result = validateComuna(comunaId)

        // Then: debe retornar error
        assertEquals("Selecciona una comuna", result)
    }

    // ========== TESTS DE REGIÓN ==========

    @Test
    fun validateRegion_conRegionSeleccionada_retornaNull() {
        // Given: ID de región válido
        val regionId = 1L

        // When: validamos
        val result = validateRegion(regionId)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateRegion_conRegionNull_retornaError() {
        // Given: región null (no seleccionada)
        val regionId: Long? = null

        // When: validamos
        val result = validateRegion(regionId)

        // Then: debe retornar error
        assertEquals("Selecciona una región", result)
    }

    @Test
    fun validateRegion_conRegionCero_retornaError() {
        // Given: región ID 0 (valor inicial)
        val regionId = 0L

        // When: validamos
        val result = validateRegion(regionId)

        // Then: debe retornar error
        assertEquals("Selecciona una región", result)
    }
}