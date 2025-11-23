package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.ShoppingApi
import com.example.looprex.data.remote.dto.DetailDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DetailRepository(
    private val api: ShoppingApi = RemoteModule.shoppingApi
) {

    suspend fun insertDetail(detail: DetailDto): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val response = api.createDetail(detail)
            if (response.success && response.data != null) {
                Result.success(response.data.detailId ?: 0L)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDetailById(id: Long): Result<DetailDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDetailById(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDetailsByBuy(buyId: Long): Result<List<DetailDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDetailsByBuy(buyId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDetailsByProduct(productId: Long): Result<List<DetailDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDetailsByProduct(productId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllDetails(): Result<List<DetailDto>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAllDetails()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDetail(id: Long, detail: DetailDto): Result<DetailDto> = withContext(Dispatchers.IO) {
        try {
            val response = api.updateDetail(id, detail)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDetail(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.deleteDetail(id)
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