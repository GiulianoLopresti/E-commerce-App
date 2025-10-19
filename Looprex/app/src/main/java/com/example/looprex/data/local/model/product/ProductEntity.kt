package com.example.looprex.data.local.model.product

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val productId: Long = 0L,
    val stock: Int,
    val productPhoto: String? = null,
    val name: String,
    val description: String,
    val price: Double,
    val statusId: Long,
    val categoryId: Long
)
