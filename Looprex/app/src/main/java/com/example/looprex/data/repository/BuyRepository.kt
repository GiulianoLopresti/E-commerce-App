package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.ShoppingApi
import com.example.looprex.data.remote.dto.BuyDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BuyRepository(
    private val api: ShoppingApi = RemoteModule.shoppingApi
) {

    suspend fun insertBuy(buy: BuyDto): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val response = api.createBuy(buy)
            if (response.success && response.data != null) {
                Result.success(response.data.buyId ?: 0L)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBuyById(id: Long): Result<BuyDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getBuyById(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBuyByOrderNumber(orderNumber: String): Result<BuyDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getBuyByOrderNumber(orderNumber)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBuysByUser(userId: Long): Result<List<BuyDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getBuysByUser(userId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBuysByStatus(statusId: Long): Result<List<BuyDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getBuysByStatus(statusId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBuy(id: Long, buy: BuyDto): Result<BuyDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateBuy(id, buy)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllBuys(): Result<List<BuyDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAllBuys()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBuy(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.deleteBuy(id)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}