package com.example.looprex.data.repository

import com.example.looprex.data.local.model.buy.BuyDao
import com.example.looprex.data.local.model.buy.BuyEntity

class BuyRepository(
    private val buyDao: BuyDao
) {

    suspend fun insertBuy(buy: BuyEntity): Result<Long> {
        return try {
            val id = buyDao.insert(buy)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBuyById(id: Long): BuyEntity? {
        return buyDao.getById(id)
    }

    suspend fun getBuysByUser(userId: Long): List<BuyEntity> {
        return buyDao.getByUser(userId)
    }

    suspend fun updateBuy(buy: BuyEntity): Result<Unit> {
        return try {
            buyDao.update(buy)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllBuys(): List<BuyEntity> {
        return buyDao.getAll()
    }
}