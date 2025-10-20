package com.example.looprex.data.local.model.detail

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface DetailDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(detail: DetailEntity): Long

    @Update
    suspend fun update(detail: DetailEntity)

    @Query("SELECT * FROM details WHERE detailId = :id LIMIT 1")
    suspend fun getById(id: Long): DetailEntity?

    @Query("SELECT * FROM details WHERE buyId = :buyId")
    suspend fun getByBuy(buyId: Long): List<DetailEntity>

    @Query("SELECT * FROM details")
    suspend fun getAll(): List<DetailEntity>

    @Query("SELECT COUNT(*) FROM details")
    suspend fun count(): Int
}