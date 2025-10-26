package com.example.looprex.data.local.model.region

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface RegionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(region: RegionEntity): Long

    @Update
    suspend fun update(region: RegionEntity)

    @Delete
    suspend fun delete(region: RegionEntity)

    @Query("SELECT * FROM regiones WHERE regionId = :id LIMIT 1")
    suspend fun getById(id: Long): RegionEntity?

    @Query("SELECT * FROM regiones")
    suspend fun getAll(): List<RegionEntity>

    @Query("SELECT COUNT(*) FROM regiones")
    suspend fun count(): Int
}