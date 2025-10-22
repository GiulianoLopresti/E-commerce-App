package com.example.looprex.ui.viewmodel.cart

import androidx.lifecycle.ViewModel
import com.example.looprex.data.local.model.product.ProductEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class CartUiState(
    val items: Map<Long, ProductEntity> = emptyMap(), // productId -> ProductEntity
    val quantities: Map<Long, Int> = emptyMap(),      // productId -> cantidad
    val subtotal: Double = 0.0,
    val iva: Double = 0.0,
    val shipping: Double = 0.0,
    val total: Double = 0.0
)

class CartViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState

    private val IVA_RATE = 0.19
    private val SHIPPING_COST = 5000.0

    fun addProduct(product: ProductEntity, quantity: Int = 1) {
        val currentItems = _uiState.value.items.toMutableMap()
        val currentQuantities = _uiState.value.quantities.toMutableMap()

        if (currentItems.containsKey(product.productId)) {
            currentQuantities[product.productId] =
                (currentQuantities[product.productId] ?: 0) + quantity
        } else {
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
        var subtotal = 0.0

        state.items.forEach { (productId, product) ->
            val quantity = state.quantities[productId] ?: 0
            subtotal += product.price * quantity
        }

        val iva = subtotal * IVA_RATE
        val total = subtotal + iva + SHIPPING_COST

        _uiState.update {
            it.copy(
                subtotal = subtotal,
                iva = iva,
                shipping = SHIPPING_COST,
                total = total
            )
        }
    }

    fun getItemCount(): Int {
        return _uiState.value.quantities.values.sum()
    }
}