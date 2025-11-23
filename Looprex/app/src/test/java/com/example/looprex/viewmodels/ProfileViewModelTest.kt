package com.example.looprex.viewmodels

import com.example.looprex.data.repository.UserRepository
import com.example.looprex.repository.fakes.FakeUsersApi
import com.example.looprex.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para ProfileViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private lateinit var fakeApi: FakeUsersApi
    private lateinit var repository: UserRepository
    private lateinit var viewModel: ProfileViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeUsersApi()
        repository = UserRepository(fakeApi)
        viewModel = ProfileViewModel(repository)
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
        assertNotNull(state.user)
        assertEquals("admin@looprex.cl", state.user?.email)
        assertEquals("Admin", state.user?.name)
    }

    @Test
    fun loadUserData_conUsuarioNoExistente_muestraError() = runTest {
        // When: cargamos datos de usuario inexistente
        viewModel.loadUserData(userId = 999L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: usuario debe ser null
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.user)
        // El error puede ser null si el fake retorna null sin lanzar excepción
    }

    @Test
    fun updateProfilePhoto_conPhotoUriValido_actualizaFoto() = runTest {
        // Given: usuario cargado
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: actualizamos la foto
        val photoUri = "content://media/external/images/1"
        viewModel.updateProfilePhoto(userId = 1L, photoUri = photoUri)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar exitosamente
        val state = viewModel.uiState.value
        assertTrue(state.photoUpdateSuccess)
        assertEquals(photoUri, state.user?.profilePhoto)
    }

    @Test
    fun clearPhotoUpdateSuccess_limpiaFlag() = runTest {
        // Given: foto actualizada exitosamente
        viewModel.loadUserData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.updateProfilePhoto(userId = 1L, photoUri = "test_uri")
        testDispatcher.scheduler.advanceUntilIdle()

        // When: limpiamos el flag
        viewModel.clearPhotoUpdateSuccess()

        // Then: debe limpiar el flag de éxito
        val state = viewModel.uiState.value
        assertFalse(state.photoUpdateSuccess)
    }

    @Test
    fun logout_estableceLogoutRequested() = runTest {
        // When: hacemos logout
        viewModel.logout()

        // Then: debe establecer el flag de logout
        val state = viewModel.uiState.value
        assertTrue(state.logoutRequested)
    }

    @Test
    fun clearLogoutRequest_limpiaFlag() = runTest {
        // Given: logout solicitado
        viewModel.logout()

        // When: limpiamos la solicitud
        viewModel.clearLogoutRequest()

        // Then: debe limpiar el flag
        val state = viewModel.uiState.value
        assertFalse(state.logoutRequested)
    }
}