package com.example.looprex.viewmodels

import com.example.looprex.data.repository.UserRepository
import com.example.looprex.repository.fakes.FakeUsersApi
import com.example.looprex.ui.viewmodel.security.SecurityViewModel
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
 * Tests para SecurityViewModel.
 * Usa Robolectric porque las validaciones usan Android APIs.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SecurityViewModelTest {

    private lateinit var fakeApi: FakeUsersApi
    private lateinit var repository: UserRepository
    private lateinit var viewModel: SecurityViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeUsersApi()
        repository = UserRepository(fakeApi)
        viewModel = SecurityViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadUserData_cargaEmailActual() = runTest {
        // When: cargamos datos del usuario 1
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe cargar el email actual
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("admin@looprex.cl", state.currentEmail)
    }

    // ========== TESTS DE CAMBIO DE CONTRASEÑA ==========

    @Test
    fun onCurrentPasswordChange_actualizaEstado() = runTest {
        // When: cambiamos la contraseña actual
        viewModel.onCurrentPasswordChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar sin error
        val state = viewModel.uiState.value
        assertEquals("Admin123!", state.currentPassword)
        assertNull(state.currentPasswordError)
    }

    @Test
    fun onNewPasswordChange_validaFortaleza() = runTest {
        // Given: contraseña actual
        viewModel.onCurrentPasswordChange("Admin123!")

        // When: nueva contraseña débil
        viewModel.onNewPasswordChange("weak")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.uiState.value
        assertNotNull(state.newPasswordError)
    }

    @Test
    fun onNewPasswordChange_igualAActual_muestraError() = runTest {
        // Given: contraseña actual
        viewModel.onCurrentPasswordChange("Admin123!")

        // When: nueva contraseña igual a la actual
        viewModel.onNewPasswordChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.uiState.value
        assertEquals("La nueva contraseña no puede ser igual a la actual", state.newPasswordError)
    }

    @Test
    fun onConfirmNewPasswordChange_validaCoincidencia() = runTest {
        // Given: nueva contraseña
        viewModel.onNewPasswordChange("NewAdmin123!")

        // When: confirmación diferente
        viewModel.onConfirmNewPasswordChange("Different123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.uiState.value
        assertEquals("Las contraseñas no coinciden", state.confirmNewPasswordError)
    }

    @Test
    fun canSubmitPassword_conTodosDatosValidos_esTrue() = runTest {
        // Given: todos los campos válidos
        viewModel.onCurrentPasswordChange("Admin123!")
        viewModel.onNewPasswordChange("NewAdmin123!")
        viewModel.onConfirmNewPasswordChange("NewAdmin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser true
        val state = viewModel.uiState.value
        assertTrue(state.canSubmitPassword)
    }

    @Test
    fun submitPasswordChange_conDatosValidos_cambiaPassword() = runTest {
        // Given: usuario cargado y contraseñas válidas
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onCurrentPasswordChange("Admin123!")
        viewModel.onNewPasswordChange("NewAdmin123!")
        viewModel.onConfirmNewPasswordChange("NewAdmin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos cambio
        viewModel.submitPasswordChange(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe ser exitoso y limpiar campos
        val state = viewModel.uiState.value
        assertTrue(state.successPassword)
        assertNull(state.errorMsg)
        assertEquals("", state.currentPassword) // Campos limpiados
        assertEquals("", state.newPassword)
        assertEquals("", state.confirmNewPassword)
    }

    @Test
    fun submitPasswordChange_conPasswordActualIncorrecta_retornaError() = runTest {
        // Given: contraseña actual incorrecta
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onCurrentPasswordChange("WrongPassword123!")
        viewModel.onNewPasswordChange("NewAdmin123!")
        viewModel.onConfirmNewPasswordChange("NewAdmin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos cambio
        viewModel.submitPasswordChange(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.uiState.value
        assertFalse(state.successPassword)
        assertNotNull(state.errorMsg)
        assertTrue(state.errorMsg?.contains("actual incorrecta") == true ||
                state.errorMsg?.contains("Contraseña actual incorrecta") == true)
    }

    // ========== TESTS DE CAMBIO DE EMAIL ==========

    @Test
    fun onNewEmailChange_actualizaYValida() = runTest {
        // When: cambiamos el email
        viewModel.onNewEmailChange("newemail@looprex.cl")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar sin error
        val state = viewModel.uiState.value
        assertEquals("newemail@looprex.cl", state.newEmail)
        assertNull(state.newEmailError)
    }

    @Test
    fun onNewEmailChange_conFormatoInvalido_muestraError() = runTest {
        // When: email inválido
        viewModel.onNewEmailChange("invalidemail")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.uiState.value
        assertEquals("Formato de email inválido", state.newEmailError)
    }

    @Test
    fun canSubmitEmail_conEmailIgualActual_esFalse() = runTest {
        // Given: usuario cargado
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: intentamos cambiar al mismo email
        viewModel.onNewEmailChange("admin@looprex.cl") // Mismo email
        viewModel.onEmailConfirmPasswordChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser false
        val state = viewModel.uiState.value
        assertFalse(state.canSubmitEmail)
    }

    @Test
    fun canSubmitEmail_conDatosValidos_esTrue() = runTest {
        // Given: usuario cargado y datos válidos
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onNewEmailChange("newemail@looprex.cl")
        viewModel.onEmailConfirmPasswordChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser true
        val state = viewModel.uiState.value
        assertTrue(state.canSubmitEmail)
    }

    @Test
    fun submitEmailChange_conDatosValidos_cambiaEmail() = runTest {
        // Given: usuario cargado y datos válidos
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onNewEmailChange("newemail@looprex.cl")
        viewModel.onEmailConfirmPasswordChange("Admin123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos cambio
        viewModel.submitEmailChange(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe ser exitoso y actualizar email actual
        val state = viewModel.uiState.value
        assertTrue(state.successEmail)
        assertNull(state.errorMsg)
        assertEquals("newemail@looprex.cl", state.currentEmail)
        assertEquals("", state.newEmail) // Campos limpiados
        assertEquals("", state.emailConfirmPassword)
    }

    @Test
    fun submitEmailChange_conPasswordIncorrecta_retornaError() = runTest {
        // Given: password incorrecta
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onNewEmailChange("newemail@looprex.cl")
        viewModel.onEmailConfirmPasswordChange("WrongPassword123!")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos cambio
        viewModel.submitEmailChange(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe fallar
        val state = viewModel.uiState.value
        assertFalse(state.successEmail)
        assertNotNull(state.errorMsg)
    }

    @Test
    fun clearSuccess_limpiaMensajes() = runTest {
        // Given: cambio exitoso de password
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onCurrentPasswordChange("Admin123!")
        viewModel.onNewPasswordChange("NewAdmin123!")
        viewModel.onConfirmNewPasswordChange("NewAdmin123!")
        viewModel.submitPasswordChange(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos
        viewModel.clearSuccess()

        // Then: debe limpiar success y error
        val state = viewModel.uiState.value
        assertFalse(state.successPassword)
        assertFalse(state.successEmail)
        assertNull(state.errorMsg)
    }
}