package com.example.looprex.data.local.model.status

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey(autoGenerate = true)
    val statusId: Long = 0L,
    val name: String
)
