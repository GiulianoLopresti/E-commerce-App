package com.example.looprex.data.local.model.role

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface RoleDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(role: RoleEntity): Long

    @Query("SELECT * FROM roles WHERE roleId = :id LIMIT 1")
    suspend fun getById(id: Long): RoleEntity?

    @Query("SELECT * FROM roles")
    suspend fun getAll(): List<RoleEntity>

    @Query("SELECT COUNT(*) FROM roles")
    suspend fun count(): Int
}