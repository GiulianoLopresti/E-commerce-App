package com.example.looprex.viewmodels

import com.example.looprex.data.repository.UserRepository
import com.example.looprex.repository.fakes.FakeUsersApi
import com.example.looprex.ui.viewmodel.personalData.PersonalDataViewModel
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
 * Tests para PersonalDataViewModel.
 * Usa Robolectric porque las validaciones pueden usar Android APIs.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PersonalDataViewModelTest {

    private lateinit var fakeApi: FakeUsersApi
    private lateinit var repository: UserRepository
    private lateinit var viewModel: PersonalDataViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeUsersApi()
        repository = UserRepository(fakeApi)
        viewModel = PersonalDataViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadUserData_cargaDatosDelUsuario() = runTest {
        // When: cargamos datos del usuario 1 (admin)
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe cargar los datos
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("11111111-1", state.rut)
        assertEquals("Admin", state.name)
        assertEquals("Test", state.lastname)
        assertEquals("911111111", state.phone)
    }

    @Test
    fun onRutChange_actualizaYValida() = runTest {
        // Given: RUT válido
        val validRut = "12345678-5"

        // When: cambiamos el RUT
        viewModel.onRutChange(validRut)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar sin error
        val state = viewModel.uiState.value
        assertEquals(validRut, state.rut)
        assertNull(state.rutError)
    }

    @Test
    fun onRutChange_conRutInvalido_muestraError() = runTest {
        // Given: RUT inválido
        val invalidRut = "12345678-0" // Dígito verificador incorrecto

        // When: cambiamos el RUT
        viewModel.onRutChange(invalidRut)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.uiState.value
        assertEquals("RUT inválido", state.rutError)
    }

    @Test
    fun onNameChange_filtraNumeros() = runTest {
        // Given: nombre con números
        val nameWithNumbers = "Juan123"

        // When: cambiamos el nombre
        viewModel.onNameChange(nameWithNumbers)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe filtrar los números
        val state = viewModel.uiState.value
        assertEquals("Juan", state.name) // Sin números
    }

    @Test
    fun onPhoneChange_soloPermiteDigitos() = runTest {
        // Given: teléfono con letras
        val phoneWithLetters = "912abc345678"

        // When: cambiamos el teléfono
        viewModel.onPhoneChange(phoneWithLetters)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe filtrar las letras
        val state = viewModel.uiState.value
        assertEquals("912345678", state.phone) // Solo dígitos
    }

    @Test
    fun canSubmit_conTodosDatosValidos_esTrue() = runTest {
        // Given: todos los campos válidos
        viewModel.onRutChange("12345678-5")
        viewModel.onNameChange("Juan")
        viewModel.onLastNameChange("Pérez")
        viewModel.onPhoneChange("912345678")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser true
        val state = viewModel.uiState.value
        assertTrue(state.canSubmit)
    }

    @Test
    fun canSubmit_conAlgunCampoInvalido_esFalse() = runTest {
        // Given: RUT inválido, resto válido
        viewModel.onRutChange("12345678-0") // Inválido
        viewModel.onNameChange("Juan")
        viewModel.onLastNameChange("Pérez")
        viewModel.onPhoneChange("912345678")
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: canSubmit debe ser false
        val state = viewModel.uiState.value
        assertFalse(state.canSubmit)
    }

    @Test
    fun submitPersonalData_conDatosValidos_retornaSuccess() = runTest {
        // Given: usuario cargado y datos válidos
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onRutChange("12345678-5")
        viewModel.onNameChange("Juan")
        viewModel.onLastNameChange("Pérez")
        viewModel.onPhoneChange("912345678")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos
        viewModel.submitPersonalData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe ser exitoso
        val state = viewModel.uiState.value
        assertTrue(state.success)
        assertNull(state.errorMsg)
    }

    @Test
    fun clearSuccess_limpiaEstado() = runTest {
        // Given: operación exitosa
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onRutChange("12345678-5")
        viewModel.onNameChange("Juan")
        viewModel.onLastNameChange("Pérez")
        viewModel.onPhoneChange("912345678")
        viewModel.submitPersonalData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos
        viewModel.clearSuccess()

        // Then: debe limpiar success y error
        val state = viewModel.uiState.value
        assertFalse(state.success)
        assertNull(state.errorMsg)
    }
}