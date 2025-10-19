package com.example.looprex.data.local.model.role

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RolDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(rol: RoleEntity): Long

    @Query("SELECT * FROM roles")
    suspend fun getAll(): List<RoleEntity>

    @Query("SELECT COUNT(*) FROM roles")
    suspend fun count(): Int
}