package com.example.looprex.data.local.model.address

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true)
    val addressId: Long = 0L,
    val street: String,
    val number: String,
    val userId: Long,
    val comunaId: Long
)
