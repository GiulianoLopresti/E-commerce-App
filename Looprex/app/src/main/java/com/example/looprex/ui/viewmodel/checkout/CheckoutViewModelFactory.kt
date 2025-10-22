package com.example.looprex.ui.viewmodel.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.looprex.data.repository.*

class CheckoutViewModelFactory(
    private val userRepository: UserRepository,
    private val addressRepository: AddressRepository,
    private val comunaRepository: ComunaRepository,
    private val regionRepository: RegionRepository,
    private val buyRepository: BuyRepository,
    private val detailRepository: DetailRepository,
    private val productRepository: ProductRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CheckoutViewModel::class.java)) {
            return CheckoutViewModel(
                userRepository,
                addressRepository,
                comunaRepository,
                regionRepository,
                buyRepository,
                detailRepository,
                productRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}