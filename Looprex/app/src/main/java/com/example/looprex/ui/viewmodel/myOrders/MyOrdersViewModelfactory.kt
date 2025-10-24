package com.example.looprex.ui.viewmodel.myOrders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.looprex.data.repository.BuyRepository
import com.example.looprex.data.repository.DetailRepository
import com.example.looprex.data.repository.ProductRepository
import com.example.looprex.data.repository.StatusRepository

class MyOrdersViewModelfactory(
    private val buyRepository: BuyRepository,
    private val detailRepository: DetailRepository,
    private val statusRepository: StatusRepository,
    private val productRepository: ProductRepository,
): ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T: ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyOrdersViewModel::class.java)) {
            return MyOrdersViewModel(
                buyRepository,
                detailRepository,
                statusRepository,
                productRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}