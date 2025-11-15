package com.example.looprex.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Event Bus para comunicar cambios entre ViewModels
 * Permite que el AdminViewModel notifique al ProductViewModel cuando hay cambios
 */
object DataEventBus {

    private val _productEvents = MutableSharedFlow<ProductEvent>(replay = 0)
    val productEvents: SharedFlow<ProductEvent> = _productEvents.asSharedFlow()

    private val _categoryEvents = MutableSharedFlow<CategoryEvent>(replay = 0)
    val categoryEvents: SharedFlow<CategoryEvent> = _categoryEvents.asSharedFlow()

    /**
     * Notifica que hubo un cambio en productos
     */
    suspend fun notifyProductChange(event: ProductEvent) {
        _productEvents.emit(event)
    }

    /**
     * Notifica que hubo un cambio en categorías
     */
    suspend fun notifyCategoryChange(event: CategoryEvent) {
        _categoryEvents.emit(event)
    }
}

/**
 * Eventos relacionados con productos
 */
sealed class ProductEvent {
    data class Created(val productId: Long) : ProductEvent()
    data class Updated(val productId: Long) : ProductEvent()
    data class Deleted(val productId: Long) : ProductEvent()
    object RefreshAll : ProductEvent()
}

/**
 * Eventos relacionados con categorías
 */
sealed class CategoryEvent {
    data class Created(val categoryId: Long) : CategoryEvent()
    data class Updated(val categoryId: Long) : CategoryEvent()
    data class Deleted(val categoryId: Long) : CategoryEvent()
    object RefreshAll : CategoryEvent()
}