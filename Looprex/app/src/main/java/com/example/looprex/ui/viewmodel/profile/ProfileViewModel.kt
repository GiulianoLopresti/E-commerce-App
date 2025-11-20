package com.example.looprex.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.remote.dto.UserDto
import com.example.looprex.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserDto? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val logoutRequested: Boolean = false,
    val photoUpdateSuccess: Boolean = false
)

class ProfileViewModel(
    private val userRepository: UserRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    fun loadUserData(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val user = userRepository.getUserById(userId).getOrNull()
                _uiState.update {
                    it.copy(
                        user = user,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar datos: ${e.message}"
                    )
                }
            }
        }
    }

    // Actualizar foto de perfil
    fun updateProfilePhoto(userId: Long, photoUri: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.updateProfilePhoto(userId, photoUri)
                if (result.isSuccess) {
                    // Recargar usuario
                    loadUserData(userId)
                    _uiState.update { it.copy(photoUpdateSuccess = true) }
                } else {
                    _uiState.update {
                        it.copy(error = "Error al actualizar foto: ${result.exceptionOrNull()?.message}")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Error: ${e.message}")
                }
            }
        }
    }

    fun clearPhotoUpdateSuccess() {
        _uiState.update { it.copy(photoUpdateSuccess = false) }
    }

    fun logout() {
        _uiState.update {
            it.copy(logoutRequested = true)
        }
    }

    fun clearLogoutRequest(){
        _uiState.update {
            it.copy(logoutRequested = false)
        }
    }
}