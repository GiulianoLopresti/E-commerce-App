package com.example.looprex.ui.viewmodel.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.looprex.data.repository.AddressRepository
import com.example.looprex.data.repository.ComunaRepository
import com.example.looprex.data.repository.RegionRepository

class AddressViewModelFactory(
    private val addressRepository: AddressRepository,
    private val regionRepository: RegionRepository,
    private val comunaRepository: ComunaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddressViewModel::class.java)) {
            return AddressViewModel(
                addressRepository,
                regionRepository,
                comunaRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}