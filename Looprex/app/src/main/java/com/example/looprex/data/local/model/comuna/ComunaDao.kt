package com.example.looprex.data.local.model.comuna

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ComunaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(comuna: ComunaEntity): Long

    @Update
    suspend fun update(comuna: ComunaEntity)

    @Delete
    suspend fun delete(comuna: ComunaEntity)

    @Query("SELECT * FROM comunas WHERE comunaId = :id LIMIT 1")
    suspend fun getById(id: Long): ComunaEntity?

    @Query("SELECT * FROM comunas WHERE regionId = :regionId")
    suspend fun getByRegion(regionId: Long): List<ComunaEntity>

    @Query("SELECT * FROM comunas")
    suspend fun getAll(): List<ComunaEntity>

    @Query("SELECT COUNT(*) FROM comunas")
    suspend fun count(): Int
}