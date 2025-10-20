package com.example.looprex.data.repository

import com.example.looprex.data.local.model.role.RoleDao
import com.example.looprex.data.local.model.role.RoleEntity

class RoleRepository(
    private val roleDao: RoleDao
) {

    suspend fun getAllRoles(): List<RoleEntity> {
        return roleDao.getAll()
    }

    suspend fun getRoleById(id: Long): RoleEntity? {
        return roleDao.getById(id)
    }
}