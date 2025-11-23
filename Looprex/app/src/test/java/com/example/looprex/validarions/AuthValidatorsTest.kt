package com.example.looprex.validarions

import com.example.looprex.domain.validations.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests para validadores de autenticación.
 * Usa Robolectric porque validateEmail usa Patterns de Android.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthValidatorsTest {

    // ========== TESTS DE EMAIL ==========

    @Test
    fun validateEmail_conEmailValido_retornaNull() {
        // Given: email válido
        val email = "user@looprex.cl"

        // When: validamos
        val result = validateEmail(email)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateEmail_conEmailVacio_retornaError() {
        // Given: email vacío
        val email = ""

        // When: validamos
        val result = validateEmail(email)

        // Then: debe retornar error
        assertEquals("El email es obligatorio", result)
    }

    @Test
    fun validateEmail_conFormatoInvalido_retornaError() {
        // Given: email con formato inválido
        val email = "invalidemail"

        // When: validamos
        val result = validateEmail(email)

        // Then: debe retornar error
        assertEquals("Formato de email inválido", result)
    }

    // ========== TESTS DE NOMBRE ==========

    @Test
    fun validateName_conNombreValido_retornaNull() {
        // Given: nombre válido
        val name = "Juan"

        // When: validamos
        val result = validateName(name)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateName_conNombreVacio_retornaError() {
        // Given: nombre vacío
        val name = ""

        // When: validamos
        val result = validateName(name)

        // Then: debe retornar error
        assertEquals("El nombre es obligatorio", result)
    }

    @Test
    fun validateName_conNumeros_retornaError() {
        // Given: nombre con números
        val name = "Juan123"

        // When: validamos
        val result = validateName(name)

        // Then: debe retornar error
        assertEquals("Solo letras y espacios permitidos", result)
    }

    @Test
    fun validateName_conCaracteresEspeciales_retornaError() {
        // Given: nombre con caracteres especiales
        val name = "Juan@"

        // When: validamos
        val result = validateName(name)

        // Then: debe retornar error
        assertEquals("Solo letras y espacios permitidos", result)
    }

    @Test
    fun validateName_conAcentos_retornaNull() {
        // Given: nombre con acentos (válido en español)
        val name = "José María"

        // When: validamos
        val result = validateName(name)

        // Then: no debe haber error
        assertNull(result)
    }

    // ========== TESTS DE APELLIDO ==========

    @Test
    fun validateLastName_conApellidoValido_retornaNull() {
        // Given: apellido válido
        val lastName = "Pérez"

        // When: validamos
        val result = validateLastName(lastName)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateLastName_conApellidoVacio_retornaError() {
        // Given: apellido vacío
        val lastName = ""

        // When: validamos
        val result = validateLastName(lastName)

        // Then: debe retornar error
        assertEquals("El apellido es obligatorio", result)
    }

    // ========== TESTS DE TELÉFONO ==========

    @Test
    fun validatePhone_conTelefonoValido_retornaNull() {
        // Given: teléfono válido (9 dígitos)
        val phone = "912345678"

        // When: validamos
        val result = validatePhone(phone)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validatePhone_conTelefonoVacio_retornaError() {
        // Given: teléfono vacío
        val phone = ""

        // When: validamos
        val result = validatePhone(phone)

        // Then: debe retornar error
        assertEquals("El teléfono es obligatorio", result)
    }

    @Test
    fun validatePhone_conLetras_retornaError() {
        // Given: teléfono con letras
        val phone = "91234567a"

        // When: validamos
        val result = validatePhone(phone)

        // Then: debe retornar error
        assertEquals("Solo números permitidos", result)
    }

    @Test
    fun validatePhone_conMenosDe9Digitos_retornaError() {
        // Given: teléfono con 8 dígitos
        val phone = "91234567"

        // When: validamos
        val result = validatePhone(phone)

        // Then: debe retornar error
        assertEquals("Debe tener 9 dígitos", result)
    }

    @Test
    fun validatePhone_conMasDe9Digitos_retornaError() {
        // Given: teléfono con 10 dígitos
        val phone = "9123456789"

        // When: validamos
        val result = validatePhone(phone)

        // Then: debe retornar error
        assertEquals("Debe tener 9 dígitos", result)
    }

    // ========== TESTS DE CONTRASEÑA SEGURA ==========

    @Test
    fun validateStrongPassword_conPasswordSegura_retornaNull() {
        // Given: password que cumple todos los requisitos
        val password = "Admin123!"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateStrongPassword_conPasswordVacia_retornaError() {
        // Given: password vacía
        val password = ""

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("La contraseña es obligatoria", result)
    }

    @Test
    fun validateStrongPassword_conMenosDe8Caracteres_retornaError() {
        // Given: password con 7 caracteres
        val password = "Abc123!"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("Mínimo 8 caracteres", result)
    }

    @Test
    fun validateStrongPassword_sinMayuscula_retornaError() {
        // Given: password sin mayúscula
        val password = "admin123!"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("Debe incluir una mayúscula", result)
    }

    @Test
    fun validateStrongPassword_sinMinuscula_retornaError() {
        // Given: password sin minúscula
        val password = "ADMIN123!"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("Debe incluir una minúscula", result)
    }

    @Test
    fun validateStrongPassword_sinNumero_retornaError() {
        // Given: password sin número
        val password = "AdminTest!"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("Debe incluir un número", result)
    }

    @Test
    fun validateStrongPassword_sinSimbolo_retornaError() {
        // Given: password sin símbolo
        val password = "Admin1234"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("Debe incluir un símbolo", result)
    }

    @Test
    fun validateStrongPassword_conEspacios_retornaError() {
        // Given: password con espacios
        val password = "Admin 123!"

        // When: validamos
        val result = validateStrongPassword(password)

        // Then: debe retornar error
        assertEquals("No debe contener espacios", result)
    }

    // ========== TESTS DE CONFIRMACIÓN DE CONTRASEÑA ==========

    @Test
    fun validateConfirmPassword_conPasswordsIguales_retornaNull() {
        // Given: passwords que coinciden
        val password = "Admin123!"
        val confirm = "Admin123!"

        // When: validamos
        val result = validateConfirmPassword(password, confirm)

        // Then: no debe haber error
        assertNull(result)
    }

    @Test
    fun validateConfirmPassword_conConfirmVacio_retornaError() {
        // Given: confirmación vacía
        val password = "Admin123!"
        val confirm = ""

        // When: validamos
        val result = validateConfirmPassword(password, confirm)

        // Then: debe retornar error
        assertEquals("Confirma tu contraseña", result)
    }

    @Test
    fun validateConfirmPassword_conPasswordsDiferentes_retornaError() {
        // Given: passwords que no coinciden
        val password = "Admin123!"
        val confirm = "Different123!"

        // When: validamos
        val result = validateConfirmPassword(password, confirm)

        // Then: debe retornar error
        assertEquals("Las contraseñas no coinciden", result)
    }
}