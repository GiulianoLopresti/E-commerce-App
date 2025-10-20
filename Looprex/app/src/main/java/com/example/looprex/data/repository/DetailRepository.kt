package com.example.looprex.data.repository

import com.example.looprex.data.local.model.detail.DetailDao
import com.example.looprex.data.local.model.detail.DetailEntity

class DetailRepository(
    private val detailDao: DetailDao
) {

    suspend fun insertDetail(detail: DetailEntity): Result<Long> {
        return try {
            val id = detailDao.insert(detail)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDetailById(id: Long): DetailEntity? {
        return detailDao.getById(id)
    }

    suspend fun getDetailsByBuy(buyId: Long): List<DetailEntity> {
        return detailDao.getByBuy(buyId)
    }

    suspend fun getAllDetails(): List<DetailEntity> {
        return detailDao.getAll()
    }
}