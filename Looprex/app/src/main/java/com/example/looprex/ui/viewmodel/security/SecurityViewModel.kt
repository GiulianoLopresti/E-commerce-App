package com.example.looprex.ui.viewmodel.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.looprex.data.repository.UserRepository
import com.example.looprex.domain.validations.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecurityUiState(
    // Datos actuales
    val currentEmail: String = "",

    // Cambio de contraseña
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",

    // Cambio de email
    val newEmail: String = "",
    val emailConfirmPassword: String = "",

    // Errores
    val currentPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmNewPasswordError: String? = null,
    val newEmailError: String? = null,
    val emailConfirmPasswordError: String? = null,

    // Estados
    val isLoading: Boolean = true,
    val isSubmittingPassword: Boolean = false,
    val isSubmittingEmail: Boolean = false,
    val canSubmitPassword: Boolean = false,
    val canSubmitEmail: Boolean = false,
    val successPassword: Boolean = false,
    val successEmail: Boolean = false,
    val errorMsg: String? = null
)

class SecurityViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecurityUiState())
    val uiState: StateFlow<SecurityUiState> = _uiState

    fun loadUserData(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val user = userRepository.getUserById(userId)
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            currentEmail = user.email,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMsg = "Error: ${e.message}")
                }
            }
        }
    }

    // ========== CAMBIO DE CONTRASEÑA ==========

    fun onCurrentPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                currentPassword = value,
                currentPasswordError = validateCurrentPassword(value)
            )
        }
        recomputeCanSubmitPassword()
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                newPassword = value,
                newPasswordError = validateNewPassword(it.currentPassword, value)
            )
        }
        // Revalidar confirmación si ya hay algo escrito
        if (_uiState.value.confirmNewPassword.isNotBlank()) {
            _uiState.update {
                it.copy(
                    confirmNewPasswordError = validateConfirmNewPassword(value, it.confirmNewPassword)
                )
            }
        }
        recomputeCanSubmitPassword()
    }

    fun onConfirmNewPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmNewPassword = value,
                confirmNewPasswordError = validateConfirmNewPassword(it.newPassword, value)
            )
        }
        recomputeCanSubmitPassword()
    }

    private fun recomputeCanSubmitPassword() {
        val s = _uiState.value
        val noErrors = listOf(
            s.currentPasswordError,
            s.newPasswordError,
            s.confirmNewPasswordError
        ).all { it == null }

        val filled = s.currentPassword.isNotBlank() &&
                s.newPassword.isNotBlank() &&
                s.confirmNewPassword.isNotBlank()

        _uiState.update { it.copy(canSubmitPassword = noErrors && filled) }
    }

    fun submitPasswordChange(userId: Long) {
        val s = _uiState.value
        if (!s.canSubmitPassword || s.isSubmittingPassword) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingPassword = true, errorMsg = null, successPassword = false)
            }
            delay(500)

            val result = userRepository.updateUserPassword(
                userId = userId,
                currentPassword = s.currentPassword,
                newPassword = s.newPassword
            )

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(
                        isSubmittingPassword = false,
                        successPassword = true,
                        // Limpiar campos
                        currentPassword = "",
                        newPassword = "",
                        confirmNewPassword = "",
                        currentPasswordError = null,
                        newPasswordError = null,
                        confirmNewPasswordError = null
                    )
                } else {
                    it.copy(
                        isSubmittingPassword = false,
                        errorMsg = result.exceptionOrNull()?.message ?: "Error al cambiar contraseña"
                    )
                }
            }
        }
    }

    // ========== CAMBIO DE EMAIL ==========

    fun onNewEmailChange(value: String) {
        _uiState.update {
            it.copy(
                newEmail = value,
                newEmailError = validateEmail(value)
            )
        }
        recomputeCanSubmitEmail()
    }

    fun onEmailConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                emailConfirmPassword = value,
                emailConfirmPasswordError = validateCurrentPassword(value)
            )
        }
        recomputeCanSubmitEmail()
    }

    private fun recomputeCanSubmitEmail() {
        val s = _uiState.value
        val noErrors = listOf(
            s.newEmailError,
            s.emailConfirmPasswordError
        ).all { it == null }

        val filled = s.newEmail.isNotBlank() && s.emailConfirmPassword.isNotBlank()
        val isDifferent = s.newEmail != s.currentEmail

        _uiState.update { it.copy(canSubmitEmail = noErrors && filled && isDifferent) }
    }

    fun submitEmailChange(userId: Long) {
        val s = _uiState.value
        if (!s.canSubmitEmail || s.isSubmittingEmail) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingEmail = true, errorMsg = null, successEmail = false)
            }
            delay(500)

            val result = userRepository.updateUserEmail(
                userId = userId,
                newEmail = s.newEmail.trim(),
                currentPassword = s.emailConfirmPassword
            )

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(
                        isSubmittingEmail = false,
                        successEmail = true,
                        currentEmail = s.newEmail.trim(),
                        // Limpiar campos
                        newEmail = "",
                        emailConfirmPassword = "",
                        newEmailError = null,
                        emailConfirmPasswordError = null
                    )
                } else {
                    it.copy(
                        isSubmittingEmail = false,
                        errorMsg = result.exceptionOrNull()?.message ?: "Error al cambiar email"
                    )
                }
            }
        }
    }

    fun clearSuccess() {
        _uiState.update {
            it.copy(successPassword = false, successEmail = false, errorMsg = null)
        }
    }
}