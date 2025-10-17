package com.example.looprex.data.model

data class Order(
    val id: String,
    val orderNumber: String,
    val orderDate: String,
    val productName: String,
    val total: Double,
    val productCount: Int,
    val imageUrl: String, // Can be a URL or a resource identifier
    val status: OrderStatus
)
enum class OrderStatus {
    PENDING,
    COMPLETED,
    CANCELLED
}
