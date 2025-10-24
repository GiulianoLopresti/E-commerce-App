package com.example.looprex.ui.viewmodel.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.looprex.data.repository.UserRepository

class SecurityViewModelFactory(
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SecurityViewModel::class.java)) {
            return SecurityViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}