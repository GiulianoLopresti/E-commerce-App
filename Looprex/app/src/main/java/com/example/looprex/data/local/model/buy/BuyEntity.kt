package com.example.looprex.data.local.model.buy

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buys")
data class BuyEntity(
    @PrimaryKey(autoGenerate = true)
    val buyId: Long = 0L,
    val orderNumber: String,
    val buyDate: Long = System.currentTimeMillis(),
    val subtotal: Int,
    val iva: Int,
    val shipping: Int,
    val total: Int,
    val paymentMethod: String,
    val statusId: Long,
    val addressId: Long,
    val userId: Long
)
