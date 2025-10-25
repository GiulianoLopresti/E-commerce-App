package com.example.looprex.ui.viewmodel.address

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.local.model.address.AddressEntity
import com.example.looprex.data.local.model.comuna.ComunaEntity
import com.example.looprex.data.local.model.region.RegionEntity
import com.example.looprex.data.repository.AddressRepository
import com.example.looprex.data.repository.ComunaRepository
import com.example.looprex.data.repository.RegionRepository
import com.example.looprex.domain.validations.*
import com.example.looprex.utils.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddressUiState(
    val street: String = "",
    val number: String = "",
    val selectedRegionId: Long? = null,
    val selectedComunaId: Long? = null,

    val regions: List<RegionEntity> = emptyList(),
    val comunas: List<ComunaEntity> = emptyList(),
    val currentAddress: AddressEntity? = null,

    val streetError: String? = null,
    val numberError: String? = null,
    val regionError: String? = null,
    val comunaError: String? = null,

    val isLoading: Boolean = true,
    val isLoadingLocation: Boolean = false,
    val isSubmitting: Boolean = false,
    val canSubmit: Boolean = false,
    val success: Boolean = false,
    val errorMsg: String? = null
)

class AddressViewModel(
    private val addressRepository: AddressRepository,
    private val regionRepository: RegionRepository,
    private val comunaRepository: ComunaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddressUiState())
    val uiState: StateFlow<AddressUiState> = _uiState

    fun loadAddressData(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            if (regionRepository.getAllRegions().isEmpty()) {
                delay(1000) // Espera 1 segundo
            }

            if (comunaRepository.getAllComunas().isEmpty()) {
                delay(1000) // Espera 1 segundo
            }

            try {
                Log.d("AddressVM", "Cargando regiones...")
                val regions = regionRepository.getAllRegions()
                Log.d("AddressVM", "Regiones cargadas: ${regions.size}")

                val addresses = addressRepository.getAddressesByUser(userId)
                val address = addresses.firstOrNull()

                if (address != null) {
                    Log.d("AddressVM", "Dirección encontrada: ${address.street}")
                    val comuna = comunaRepository.getComunaById(address.comunaId)
                    val regionId = comuna?.regionId

                    val comunas = if (regionId != null) {
                        comunaRepository.getComunasByRegion(regionId)
                    } else emptyList()

                    Log.d("AddressVM", "Comuna: ${comuna?.name}, Región ID: $regionId")

                    _uiState.update {
                        it.copy(
                            street = address.street,
                            number = address.number,
                            selectedRegionId = regionId,
                            selectedComunaId = address.comunaId,
                            regions = regions,
                            comunas = comunas,
                            currentAddress = address,
                            isLoading = false
                        )
                    }
                } else {
                    Log.d("AddressVM", "No existe dirección")
                    _uiState.update {
                        it.copy(
                            regions = regions,
                            comunas = emptyList(),
                            isLoading = false
                        )
                    }
                }

                recomputeCanSubmit()
            } catch (e: Exception) {
                Log.e("AddressVM", "Error al cargar datos: ${e.message}")
                _uiState.update {
                    it.copy(isLoading = false, errorMsg = "Error: ${e.message}")
                }
            }
        }
    }

    fun useCurrentLocation(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocation = true, errorMsg = null) }

            try {
                val locationHelper = LocationHelper(context)

                if (!locationHelper.hasLocationPermission()) {
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            errorMsg = "Necesitas activar los permisos de ubicación"
                        )
                    }
                    return@launch
                }

                val location = locationHelper.getCurrentLocation()

                if (location != null) {
                    val addressFromGps = locationHelper.getAddressFromLocation(location)

                    if (addressFromGps != null) {
                        // Buscar región que coincida
                        val matchedRegion = _uiState.value.regions.find {
                            it.name.contains(addressFromGps.region, ignoreCase = true) ||
                                    addressFromGps.region.contains(it.name, ignoreCase = true)
                        }

                        if (matchedRegion != null) {
                            // Cargar comunas de esa región
                            val comunas = comunaRepository.getComunasByRegion(matchedRegion.regionId)

                            // Buscar comuna que coincida
                            val matchedComuna = comunas.find {
                                it.name.contains(addressFromGps.comuna, ignoreCase = true) ||
                                        addressFromGps.comuna.contains(it.name, ignoreCase = true)
                            }

                            _uiState.update {
                                it.copy(
                                    street = addressFromGps.street,
                                    number = addressFromGps.number,
                                    selectedRegionId = matchedRegion.regionId,
                                    selectedComunaId = matchedComuna?.comunaId,
                                    comunas = comunas,
                                    isLoadingLocation = false
                                )
                            }

                            recomputeCanSubmit()
                        } else {
                            _uiState.update {
                                it.copy(
                                    street = addressFromGps.street,
                                    number = addressFromGps.number,
                                    isLoadingLocation = false,
                                    errorMsg = "No se pudo identificar la región. Selecciónala manualmente."
                                )
                            }
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoadingLocation = false,
                                errorMsg = "No se pudo obtener la dirección de la ubicación"
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            errorMsg = "No se pudo obtener tu ubicación. Verifica que el GPS esté activado."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingLocation = false,
                        errorMsg = "Error al obtener ubicación: ${e.message}"
                    )
                }
            }
        }
    }

    fun onStreetChange(value: String) {
        _uiState.update {
            it.copy(street = value, streetError = validateStreet(value))
        }
        recomputeCanSubmit()
    }

    fun onNumberChange(value: String) {
        _uiState.update {
            it.copy(number = value, numberError = validateNumber(value))
        }
        recomputeCanSubmit()
    }

    fun onRegionSelected(regionId: Long) {
        viewModelScope.launch {
            Log.d("AddressVM", "Región seleccionada: $regionId")

            val comunas = comunaRepository.getComunasByRegion(regionId)
            Log.d("AddressVM", "Comunas cargadas: ${comunas.size}")

            _uiState.update {
                it.copy(
                    selectedRegionId = regionId,
                    selectedComunaId = null,
                    comunas = comunas,
                    regionError = null,
                    comunaError = null
                )
            }
            recomputeCanSubmit()
        }
    }

    fun onComunaSelected(comunaId: Long) {
        Log.d("AddressVM", "Comuna seleccionada: $comunaId")
        _uiState.update {
            it.copy(selectedComunaId = comunaId, comunaError = null)
        }
        recomputeCanSubmit()
    }

    private fun recomputeCanSubmit() {
        val s = _uiState.value

        // Validar campos
        val streetErr = validateStreet(s.street)
        val numberErr = validateNumber(s.number)
        val regionErr = validateRegion(s.selectedRegionId)
        val comunaErr = validateComuna(s.selectedComunaId)

        _uiState.update {
            it.copy(
                streetError = streetErr,
                numberError = numberErr,
                regionError = regionErr,
                comunaError = comunaErr
            )
        }

        val noErrors = listOf(streetErr, numberErr, regionErr, comunaErr).all { it == null }
        val filled = s.street.isNotBlank() && s.number.isNotBlank() &&
                s.selectedRegionId != null && s.selectedComunaId != null

        _uiState.update { it.copy(canSubmit = noErrors && filled) }
    }

    fun submitAddress(userId: Long) {
        val s = _uiState.value
        if (!s.canSubmit || s.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMsg = null, success = false) }
            delay(500)

            try {
                val address = AddressEntity(
                    addressId = s.currentAddress?.addressId ?: 0L,
                    street = s.street.trim(),
                    number = s.number.trim(),
                    userId = userId,
                    comunaId = s.selectedComunaId!!
                )

                val result = if (s.currentAddress != null) {
                    // Actualizar dirección existente
                    addressRepository.updateAddress(address)
                } else {
                    // Crear nueva dirección
                    addressRepository.insertAddress(address)
                }

                _uiState.update {
                    if (result.isSuccess) {
                        it.copy(isSubmitting = false, success = true)
                    } else {
                        it.copy(
                            isSubmitting = false,
                            errorMsg = result.exceptionOrNull()?.message ?: "Error al guardar"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMsg = "Error: ${e.message}")
                }
            }
        }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(success = false, errorMsg = null) }
    }
}