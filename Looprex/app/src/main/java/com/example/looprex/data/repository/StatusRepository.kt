package com.example.looprex.data.repository

import com.example.looprex.data.local.model.status.StatusDao
import com.example.looprex.data.local.model.status.StatusEntity

class StatusRepository(
    private val statusDao: StatusDao
) {

    suspend fun getAllStatuses(): List<StatusEntity> {
        return statusDao.getAll()
    }

    suspend fun getStatusById(id: Long): StatusEntity? {
        return statusDao.getById(id)
    }
}