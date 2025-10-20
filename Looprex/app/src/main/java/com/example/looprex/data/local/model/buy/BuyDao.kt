package com.example.looprex.data.local.model.buy

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface BuyDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(buy: BuyEntity): Long

    @Update
    suspend fun update(buy: BuyEntity)

    @Query("SELECT * FROM buys WHERE buyId = :id LIMIT 1")
    suspend fun getById(id: Long): BuyEntity?

    @Query("SELECT * FROM buys WHERE userId = :userId ORDER BY buyDate DESC")
    suspend fun getByUser(userId: Long): List<BuyEntity>

    @Query("SELECT * FROM buys ORDER BY buyDate DESC")
    suspend fun getAll(): List<BuyEntity>

    @Query("SELECT COUNT(*) FROM buys")
    suspend fun count(): Int
}