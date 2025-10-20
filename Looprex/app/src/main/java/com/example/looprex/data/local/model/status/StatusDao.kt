package com.example.looprex.data.local.model.status

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface StatusDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(status: StatusEntity): Long

    @Query("SELECT * FROM statuses WHERE statusId = :id LIMIT 1")
    suspend fun getById(id: Long): StatusEntity?

    @Query("SELECT * FROM statuses")
    suspend fun getAll(): List<StatusEntity>

    @Query("SELECT COUNT(*) FROM statuses")
    suspend fun count(): Int
}