package com.example.looprex.data.local.model.comuna

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comunas")
data class ComunaEntity(
    @PrimaryKey(autoGenerate = true)
    val comunaId: Long = 0L,
    val name: String,
    val regionId: Long
)
