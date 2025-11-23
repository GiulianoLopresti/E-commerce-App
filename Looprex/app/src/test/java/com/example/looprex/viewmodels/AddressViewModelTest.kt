package com.example.looprex.viewmodels

import com.example.looprex.data.repository.AddressRepository
import com.example.looprex.data.repository.ComunaRepository
import com.example.looprex.data.repository.RegionRepository
import com.example.looprex.repository.fakes.FakeGeographyApi
import com.example.looprex.ui.viewmodel.address.AddressViewModel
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
 * Tests para AddressViewModel.
 * Usa Robolectric porque el ViewModel usa android.util.Log.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AddressViewModelTest {

    private lateinit var fakeApi: FakeGeographyApi
    private lateinit var addressRepository: AddressRepository
    private lateinit var regionRepository: RegionRepository
    private lateinit var comunaRepository: ComunaRepository
    private lateinit var viewModel: AddressViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeGeographyApi()
        addressRepository = AddressRepository(fakeApi)
        regionRepository = RegionRepository(fakeApi)
        comunaRepository = ComunaRepository(fakeApi)
        viewModel = AddressViewModel(addressRepository, regionRepository, comunaRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadAddressData_cargaRegionesYDireccion() = runTest {
        // When: cargamos datos para usuario 1
        viewModel.loadAddressData(userId = 1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe cargar regiones y dirección
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.regions.size) // 2 regiones pre-cargadas
        assertNotNull(state.currentAddress) // Tiene dirección pre-cargada
    }

    @Test
    fun onStreetChange_actualizaYValida() = runTest {
        // Given: calle válida
        val street = "Av. Providencia"

        // When: cambiamos la calle
        viewModel.onStreetChange(street)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe actualizar sin error
        val state = viewModel.uiState.value
        assertEquals(street, state.street)
        assertNull(state.streetError)
    }

    @Test
    fun onStreetChange_conCalleCorta_muestraError() = runTest {
        // Given: calle muy corta
        val street = "Ab"

        // When: cambiamos la calle
        viewModel.onStreetChange(street)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe mostrar error
        val state = viewModel.uiState.value
        assertEquals("Mínimo 3 caracteres", state.streetError)
    }

    @Test
    fun onRegionSelected_cargaComunasDeLaRegion() = runTest {
        // Given: datos cargados
        viewModel.loadAddressData(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: seleccionamos Región Metropolitana (ID 1)
        viewModel.onRegionSelected(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe cargar comunas de esa región
        val state = viewModel.uiState.value
        assertEquals(1L, state.selectedRegionId)
        assertEquals(3, state.comunas.size) // 3 comunas de RM pre-cargadas
        assertNull(state.selectedComunaId) // Se resetea la comuna
    }

    @Test
    fun submitAddress_conDatosValidos_retornaSuccess() = runTest {
        // Given: dirección válida sin dirección previa (crear nueva)
        viewModel.loadAddressData(2L) // Usuario sin dirección
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onStreetChange("Av. Libertador")
        viewModel.onNumberChange("1234")
        viewModel.onRegionSelected(1L)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onComunaSelected(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        // When: enviamos
        viewModel.submitAddress(userId = 2L)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: debe ser exitoso
        val state = viewModel.uiState.value
        assertTrue(state.success)
        assertNull(state.errorMsg)
    }

    @Test
    fun canSubmit_conDatosIncompletos_esFalse() = runTest {
        // Given: solo algunos campos llenos
        viewModel.onStreetChange("Av. Providencia")
        viewModel.onNumberChange("1234")
        // Falta región y comuna
        testDispatcher.scheduler.advanceUntilIdle()

        // Then: no puede enviar
        val state = viewModel.uiState.value
        assertFalse(state.canSubmit)
    }
}