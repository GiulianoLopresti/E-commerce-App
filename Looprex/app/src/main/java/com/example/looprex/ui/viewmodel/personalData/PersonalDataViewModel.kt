package com.example.looprex.ui.viewmodel.personalData

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.repository.UserRepository
import com.example.looprex.domain.validations.validateLastName
import com.example.looprex.domain.validations.validateName
import com.example.looprex.domain.validations.validatePhone
import com.example.looprex.domain.validations.validateRut
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersonalDataUiState(
    val rut: String = "",
    val name: String = "",
    val lastName: String = "",
    val phone: String = "",

    val rutError: String? = null,
    val nameError: String? = null,
    val lastNameError: String? = null,
    val phoneError: String? = null,

    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val canSubmit: Boolean = false,
    val success: Boolean = false,
    val errorMsg: String? = null
)

class PersonalDataViewModel(
    private val userRepository: UserRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(PersonalDataUiState())
    val uiState: StateFlow<PersonalDataUiState> = _uiState

    private fun recomputeCanSubmit() {
        val s = _uiState.value
        val noErrors = listOf(s.rutError, s.nameError, s.lastNameError, s.phoneError).all { it == null }
        val filled = s.rut.isNotBlank() && s.name.isNotBlank() && s.lastName.isNotBlank() && s.phone.isNotBlank()
        _uiState.update { it.copy(canSubmit = noErrors && filled) }
    }

    fun loadUserData(userId: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                )
            }

            try {
                val user = userRepository.getUserById(userId)
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            rut = user.rut,
                            name = user.name,
                            lastName = user.lastName,
                            phone = user.phone,
                            isLoading = false
                        )
                    }
                    recomputeCanSubmit()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false, errorMsg = "Error: ${e.message}"
                    )
                }
            }
        }
    }

    fun onRutChange(value: String) {
        _uiState.update {
            it.copy(
                rut = value,
                rutError = validateRut(value)
            )
        }
        recomputeCanSubmit()
    }

    fun onNameChange(value: String) {
        val filtered = value.filter { it.isLetter() || it.isWhitespace() }
        _uiState.update {
            it.copy(name = filtered, nameError = validateName(filtered))
        }
        recomputeCanSubmit()
    }

    fun onLastNameChange(value: String) {
        val filtered = value.filter { it.isLetter() || it.isWhitespace() }
        _uiState.update {
            it.copy(lastName = filtered, lastNameError = validateLastName(filtered))
        }
        recomputeCanSubmit()
    }

    fun onPhoneChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update {
            it.copy(phone = digitsOnly, phoneError = validatePhone(digitsOnly))
        }
        recomputeCanSubmit()
    }

    fun submitPersonalData(userId: Long) {
        val s = _uiState.value
        if (!s.canSubmit || s.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMsg = null, success = false) }
            delay(500)

            val result = userRepository.updateUserPersonalData(
                userId = userId,
                rut = s.rut.trim(),
                name = s.name.trim(),
                lastName = s.lastName.trim(),
                phone = s.phone.trim()
            )

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(isSubmitting = false, success = true)
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMsg = result.exceptionOrNull()?.message ?: "Error al actualizar"
                    )
                }
            }
        }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(success = false, errorMsg = null) }
    }
}