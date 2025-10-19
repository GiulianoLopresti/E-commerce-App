package com.example.looprex.data.local.model.buy

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buys")
data class BuyEntity(
    @PrimaryKey(autoGenerate = true)
    val buyId: Long = 0L,
    val orderNumber: String,
    val buyDate: Long = System.currentTimeMillis(),
    val subtotal: Double,
    val iva: Double,
    val shipping: Double,
    val total: Double,
    val paymentMethod: String,
    val statusId: Long,
    val addressId: Long,
    val userId: Long
)
