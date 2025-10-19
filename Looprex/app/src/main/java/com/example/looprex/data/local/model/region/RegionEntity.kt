package com.example.looprex.data.local.model.region

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "regiones")
data class RegionEntity(
    @PrimaryKey(autoGenerate = true)
    val regionId: Long = 0L,
    val name: String
)
