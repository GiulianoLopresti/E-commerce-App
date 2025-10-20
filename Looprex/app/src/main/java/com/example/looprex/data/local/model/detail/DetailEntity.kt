package com.example.looprex.data.local.model.detail

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "details")
data class DetailEntity(
    @PrimaryKey(autoGenerate = true)
    val detailId: Long = 0L,
    val buyId: Long,
    val productId: Long,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
)