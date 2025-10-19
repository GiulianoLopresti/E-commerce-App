package com.example.looprex.data.local.model.role

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roles")
data class RoleEntity(
    @PrimaryKey(autoGenerate = true)
    val roleId: Long = 0L,
    val name: String
)