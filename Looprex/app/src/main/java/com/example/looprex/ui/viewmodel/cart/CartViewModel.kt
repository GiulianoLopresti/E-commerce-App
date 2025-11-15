package com.example.looprex.ui.viewmodel.cart

import androidx.lifecycle.ViewModel
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.utils.PriceFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class CartUiState(
    val items: Map<Long, ProductEntity> = emptyMap(),
    val quantities: Map<Long, Int> = emptyMap(),
    val subtotal: Int = 0,
    val iva: Int = 0,
    val shipping: Int = 0,
    val total: Int = 0
)

const val shippingCost = 5000 //eliminar ?

class CartViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState

    fun addProduct(product: ProductEntity, quantity: Int = 1) {
        val currentItems = _uiState.value.items.toMutableMap()
        val currentQuantities = _uiState.value.quantities.toMutableMap()

        if (currentItems.containsKey(product.productId)) {
            val newQuantity = (currentQuantities[product.productId] ?: 0) + quantity
            if (newQuantity > product.stock) {
                return
            }
            currentQuantities[product.productId] = newQuantity
        } else {
            if (quantity > product.stock) {
                return
            }
            currentItems[product.productId] = product
            currentQuantities[product.productId] = quantity
        }

        _uiState.update {
            it.copy(
                items = currentItems,
                quantities = currentQuantities
            )
        }
        recalculateTotals()
    }

    fun updateQuantity(productId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeProduct(productId)
            return
        }

        val currentQuantities = _uiState.value.quantities.toMutableMap()
        currentQuantities[productId] = newQuantity

        _uiState.update { it.copy(quantities = currentQuantities) }
        recalculateTotals()
    }

    fun removeProduct(productId: Long) {
        val currentItems = _uiState.value.items.toMutableMap()
        val currentQuantities = _uiState.value.quantities.toMutableMap()

        currentItems.remove(productId)
        currentQuantities.remove(productId)

        _uiState.update {
            it.copy(
                items = currentItems,
                quantities = currentQuantities
            )
        }
        recalculateTotals()
    }

    fun clearCart() {
        _uiState.update {
            CartUiState()
        }
    }

    private fun recalculateTotals() {
        val state = _uiState.value
        var subtotal = 0

        state.items.forEach { (productId, product) ->
            val quantity = state.quantities[productId] ?: 0
            subtotal += product.price * quantity
        }

        val iva = PriceFormatter.calculateIva(subtotal)
        val total = subtotal + iva + shippingCost

        _uiState.update {
            it.copy(
                subtotal = subtotal,
                iva = iva,
                shipping = shippingCost,
                total = total
            )
        }
    }

    fun getItemCount(): Int {
        return _uiState.value.quantities.values.sum()
    }
}