package com.example.looprex.data.local.model.user

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userId: Long =  0L,

    val rut: String,
    val name: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val password: String,
    val profilePhoto: String? = null,
    val roleId: Int,
    val statusId: Long
)
