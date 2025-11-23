package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.ProductsApi
import com.example.looprex.data.remote.dto.StatusDto

class StatusRepository(
    private val api: ProductsApi = RemoteModule.productsApi
) {

    suspend fun getAllStatuses(): Result<List<StatusDto>> = try {
        val response = api.getAllStatuses()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getStatusById(statusId: Long): Result<StatusDto> = try {
        val response = api.getStatusById(statusId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}