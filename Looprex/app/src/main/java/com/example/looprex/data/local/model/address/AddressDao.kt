package com.example.looprex.data.local.model.address

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AddressDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(address: AddressEntity): Long

    @Update
    suspend fun update(address: AddressEntity)

    @Delete
    suspend fun delete(address: AddressEntity)

    @Query("SELECT * FROM addresses WHERE addressId = :id LIMIT 1")
    suspend fun getById(id: Long): AddressEntity?

    @Query("SELECT * FROM addresses WHERE userId = :userId")
    suspend fun getByUser(userId: Long): List<AddressEntity>

    @Query("SELECT * FROM addresses")
    suspend fun getAll(): List<AddressEntity>

    @Query("SELECT COUNT(*) FROM addresses")
    suspend fun count(): Int
}