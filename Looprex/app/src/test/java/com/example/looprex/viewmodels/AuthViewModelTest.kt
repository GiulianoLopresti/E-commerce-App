package com.example.looprex.viewmodels

import com.example.looprex.data.repository.UserRepository
import com.example.looprex.repository.fakes.FakeUsersApi
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests para AuthViewModel.
 * Usa Robolectric porque las validaciones usan Patterns de Android.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthViewModelTest {

    private lateinit var fakeApi: FakeUsersApi
    private lateinit var repository: UserRepository
    private lateinit var viewModel: AuthViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeUsersApi()
        repository = UserRepository(fakeApi)
        viewModel = AuthViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ========== TESTS DE LOGIN UI ==========

    @Test
    fun loginEmail_cuandoCambia_actualizaEstadoYValidaEmail() = runTest {
        // Given: email válido
        val validEmail = "admin@looprex.cl"

        // When: cambiamos el email
        viewModel.onLoginEmailChange(validEmail)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar el estado sin error
        val state = viewModel.login.value
        assertEquals(validEmail, state.email)
        assertNull(state.emailError)
    }

    @Test
    fun loginEmail_conFormatoInvalido_muestraError() = runTest {
        // Given: email inválido
        val invalidEmail = "notanemail"

        // When: cambiamos el email
        viewModel.onLoginEmailChange(invalidEmail)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.login.value
        assertEquals(invalidEmail, state.email)
        assertEquals("Formato de email inválido", state.emailError)
    }

    @Test
    fun loginPassword_cuandoCambia_actualizaEstado() = runTest {
        // Given: password
        val password = "Admin123!"

        // When: cambiamos la password
        viewModel.onLoginPassChange(password)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar el estado
        val state = viewModel.login.value
        assertEquals(password, state.pass)
    }

    @Test
    fun loginCanSubmit_conDatosValidos_esTrue() = runTest {
        // Given: email y password válidos
        viewModel.onLoginEmailChange("admin@looprex.cl")
        viewModel.onLoginPassChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser true
        val state = viewModel.login.value
        assertTrue(state.canSubmit)
    }

    @Test
    fun loginCanSubmit_conEmailInvalido_esFalse() = runTest {
        // Given: email inválido y password válido
        viewModel.onLoginEmailChange("invalidemail")
        viewModel.onLoginPassChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser false
        val state = viewModel.login.value
        assertFalse(state.canSubmit)
    }

    @Test
    fun loginCanSubmit_conCamposVacios_esFalse() = runTest {
        // Given: campos vacíos
        viewModel.onLoginEmailChange("")
        viewModel.onLoginPassChange("")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser false
        val state = viewModel.login.value
        assertFalse(state.canSubmit)
    }

    // ========== TESTS DE LOGIN SUBMIT ==========

    @Test
    fun submitLogin_conCredencialesValidas_retornaSuccess() = runTest {
        // Given: credenciales correctas
        viewModel.onLoginEmailChange("admin@looprex.cl")
        viewModel.onLoginPassChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos el login
        viewModel.submitLogin()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe ser exitoso
        val state = viewModel.login.value
        assertTrue(state.success)
        assertNull(state.errorMsg)
        assertNotNull(state.userId)
        assertEquals(1L, state.userId) // Admin user tiene ID 1
    }

    @Test
    fun submitLogin_conPasswordIncorrecta_retornaError() = runTest {
        // Given: email correcto pero password incorrecta
        viewModel.onLoginEmailChange("admin@looprex.cl")
        viewModel.onLoginPassChange("WrongPassword123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos el login
        viewModel.submitLogin()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.login.value
        assertFalse(state.success)
        assertNotNull(state.errorMsg)
        assertEquals("Credenciales inválidas", state.errorMsg)
    }

    @Test
    fun submitLogin_conEmailNoExistente_retornaError() = runTest {
        // Given: email que no existe
        viewModel.onLoginEmailChange("noexiste@looprex.cl")
        viewModel.onLoginPassChange("Password123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos el login
        viewModel.submitLogin()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.login.value
        assertFalse(state.success)
        assertNotNull(state.errorMsg)
    }

    @Test
    fun clearLoginResult_limpiaSuccessYError() = runTest {
        // Given: login exitoso
        viewModel.onLoginEmailChange("admin@looprex.cl")
        viewModel.onLoginPassChange("Admin123!")
        viewModel.submitLogin()
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos el resultado
        viewModel.clearLoginResult()

        // Then: debe limpiar success y error
        val state = viewModel.login.value
        assertFalse(state.success)
        assertNull(state.errorMsg)
    }

    // ========== TESTS DE REGISTER UI ==========

    @Test
    fun registerName_cuandoCambia_actualizaEstadoYValida() = runTest {
        // Given: nombre válido
        val name = "Juan"

        // When: cambiamos el nombre
        viewModel.onNameChange(name)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar sin error
        val state = viewModel.register.value
        assertEquals(name, state.name)
        assertNull(state.nameError)
    }

    @Test
    fun registerName_conNumeros_filtraNumeros() = runTest {
        // Given: nombre con números
        val nameWithNumbers = "Juan123"

        // When: cambiamos el nombre
        viewModel.onNameChange(nameWithNumbers)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe filtrar los números
        val state = viewModel.register.value
        assertEquals("Juan", state.name) // Sin números
    }

    @Test
    fun registerPhone_soloPermiteDigitos() = runTest {
        // Given: teléfono con letras
        val phoneWithLetters = "912abc345678"

        // When: cambiamos el teléfono
        viewModel.onPhoneChange(phoneWithLetters)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe filtrar las letras
        val state = viewModel.register.value
        assertEquals("912345678", state.phone) // Solo dígitos
    }

    @Test
    fun registerPassword_validaFortaleza() = runTest {
        // Given: password débil
        val weakPassword = "123"

        // When: cambiamos la password
        viewModel.onRegisterPassChange(weakPassword)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.register.value
        assertNotNull(state.passError)
    }

    @Test
    fun registerConfirm_validaCoincidencia() = runTest {
        // Given: password y confirmación diferente
        viewModel.onRegisterPassChange("Admin123!")
        viewModel.onConfirmChange("Different123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.register.value
        assertEquals("Las contraseñas no coinciden", state.confirmError)
    }

    @Test
    fun registerCanSubmit_conTodosDatosValidos_esTrue() = runTest {
        // Given: todos los campos válidos
        viewModel.onNameChange("Juan")
        viewModel.onLastNameChange("Pérez")
        viewModel.onRegisterEmailChange("juan@looprex.cl")
        viewModel.onPhoneChange("912345678")
        viewModel.onRegisterPassChange("Admin123!")
        viewModel.onConfirmChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser true
        val state = viewModel.register.value
        assertTrue(state.canSubmit)
    }

    @Test
    fun registerCanSubmit_conAlgunCampoInvalido_esFalse() = runTest {
        // Given: email inválido, resto válido
        viewModel.onNameChange("Juan")
        viewModel.onLastNameChange("Pérez")
        viewModel.onRegisterEmailChange("invalidemail")
        viewModel.onPhoneChange("912345678")
        viewModel.onRegisterPassChange("Admin123!")
        viewModel.onConfirmChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser false
        val state = viewModel.register.value
        assertFalse(state.canSubmit)
    }

    // ========== TESTS DE REGISTER SUBMIT ==========

    @Test
    fun submitRegister_conDatosValidos_retornaSuccess() = runTest {
        // Given: todos los campos válidos
        viewModel.onNameChange("Nuevo")
        viewModel.onLastNameChange("Usuario")
        viewModel.onRegisterEmailChange("nuevo@looprex.cl")
        viewModel.onPhoneChange("933333333")
        viewModel.onRegisterPassChange("Nuevo123!")
        viewModel.onConfirmChange("Nuevo123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos el registro
        viewModel.submitRegister()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe ser exitoso
        val state = viewModel.register.value
        assertTrue(state.success)
        assertNull(state.errorMsg)
    }

    @Test
    fun submitRegister_conEmailDuplicado_retornaError() = runTest {
        // Given: email que ya existe
        viewModel.onNameChange("Test")
        viewModel.onLastNameChange("User")
        viewModel.onRegisterEmailChange("admin@looprex.cl") // Ya existe
        viewModel.onPhoneChange("944444444")
        viewModel.onRegisterPassChange("Test123!")
        viewModel.onConfirmChange("Test123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos el registro
        viewModel.submitRegister()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.register.value
        assertFalse(state.success)
        assertNotNull(state.errorMsg)
        assertTrue(state.errorMsg?.contains("email") == true)
    }

    @Test
    fun clearRegisterResult_limpiaSuccessYError() = runTest {
        // Given: registro exitoso
        viewModel.onNameChange("Nuevo")
        viewModel.onLastNameChange("Usuario")
        viewModel.onRegisterEmailChange("nuevo@looprex.cl")
        viewModel.onPhoneChange("933333333")
        viewModel.onRegisterPassChange("Nuevo123!")
        viewModel.onConfirmChange("Nuevo123!")
        viewModel.submitRegister()
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos el resultado
        viewModel.clearRegisterResult()

        // Then: debe limpiar success y error
        val state = viewModel.register.value
        assertFalse(state.success)
        assertNull(state.errorMsg)
    }
}