package com.example.looprex.validarions

import com.example.looprex.domain.validations.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests para validadores de perfil.
 */
class ProfileValidatorsTest {

    // ========== TESTS DE RUT ==========

    @Test
    fun validateRut_conRutValido_retornaNull() {
        // Given: RUT válido con dígito verificador correcto
        val rut = "12345678-5"

        // When: validamos
        val result = validateRut(rut)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateRut_conRutVacio_retornaError() {
        // Given: RUT vacío
        val rut = ""

        // When: validamos
        val result = validateRut(rut)

        // Then: debe retornar error
        assertEquals("El RUT es obligatorio", result)
    }

    @Test
    fun validateRut_sinGuion_retornaError() {
        // Given: RUT sin guion
        val rut = "123456785"

        // When: validamos
        val result = validateRut(rut)

        // Then: debe retornar error
        assertEquals("Formato inválido (ej: 12345678-9)", result)
    }

    @Test
    fun validateRut_conFormatoInvalido_retornaError() {
        // Given: RUT con más de un guion
        val rut = "12345-678-5"

        // When: validamos
        val result = validateRut(rut)

        // Then: debe retornar error
        assertEquals("Formato inválido", result)
    }

    @Test
    fun validateRut_conMenosDe7Digitos_retornaError() {
        // Given: RUT con 6 dígitos
        val rut = "123456-7"

        // When: validamos
        val result = validateRut(rut)

        // Then: debe retornar error
        assertEquals("El RUT debe tener 7-8 dígitos", result)
    }

    @Test
    fun validateRut_conDigitoVerificadorInvalido_retornaError() {
        // Given: RUT con dígito verificador incorrecto
        val rut = "12345678-0" // El correcto es 5

        // When: validamos
        val result = validateRut(rut)

        // Then: debe retornar error
        assertEquals("RUT inválido", result)
    }

    @Test
    fun validateRut_conLetrasEnNumero_retornaError() {
        // Given: RUT con letras en la parte numérica
        val rut = "1234567a-5"

        // When: validamos
        val result = validateRut(rut)

        // Then: debe retornar error
        assertEquals("El RUT debe tener 7-8 dígitos", result)
    }

    // ========== TESTS DE CONTRASEÑA ACTUAL ==========

    @Test
    fun validateCurrentPassword_conPasswordValida_retornaNull() {
        // Given: password no vacía
        val password = "MyPassword123"

        // When: validamos
        val result = validateCurrentPassword(password)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateCurrentPassword_conPasswordVacia_retornaError() {
        // Given: password vacía
        val password = ""

        // When: validamos
        val result = validateCurrentPassword(password)

        // Then: debe retornar error
        assertEquals("La contraseña no puede estar vacía", result)
    }

    // ========== TESTS DE NUEVA CONTRASEÑA ==========

    @Test
    fun validateNewPassword_conPasswordValidaDiferente_retornaNull() {
        // Given: nueva password válida y diferente de la actual
        val currentPassword = "OldPassword123!"
        val newPassword = "NewPassword456!"

        // When: validamos
        val result = validateNewPassword(currentPassword, newPassword)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateNewPassword_conPasswordDebil_retornaError() {
        // Given: nueva password que no cumple requisitos
        val currentPassword = "OldPassword123!"
        val newPassword = "weak"

        // When: validamos
        val result = validateNewPassword(currentPassword, newPassword)

        // Then: debe retornar error de password débil
        assertNotNull(result)
        assertTrue(result!!.contains("Mínimo 8 caracteres") ||
                result.contains("mayúscula") ||
                result.contains("número") ||
                result.contains("símbolo"))
    }

    @Test
    fun validateNewPassword_conPasswordIgualAActual_retornaError() {
        // Given: nueva password igual a la actual
        val currentPassword = "SamePassword123!"
        val newPassword = "SamePassword123!"

        // When: validamos
        val result = validateNewPassword(currentPassword, newPassword)

        // Then: debe retornar error
        assertEquals("La nueva contraseña no puede ser igual a la actual", result)
    }

    // ========== TESTS DE CONFIRMACIÓN DE NUEVA CONTRASEÑA ==========

    @Test
    fun validateConfirmNewPassword_conPasswordsIguales_retornaNull() {
        // Given: passwords que coinciden
        val newPassword = "NewPassword123!"
        val confirmPassword = "NewPassword123!"

        // When: validamos
        val result = validateConfirmNewPassword(newPassword, confirmPassword)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateConfirmNewPassword_conConfirmVacio_retornaError() {
        // Given: confirmación vacía
        val newPassword = "NewPassword123!"
        val confirmPassword = ""

        // When: validamos
        val result = validateConfirmNewPassword(newPassword, confirmPassword)

        // Then: debe retornar error
        assertEquals("Confirma tu contraseña", result)
    }

    @Test
    fun validateConfirmNewPassword_conPasswordsDiferentes_retornaError() {
        // Given: passwords que no coinciden
        val newPassword = "NewPassword123!"
        val confirmPassword = "DifferentPassword123!"

        // When: validamos
        val result = validateConfirmNewPassword(newPassword, confirmPassword)

        // Then: debe retornar error
        assertEquals("Las contraseñas no coinciden", result)
    }
}