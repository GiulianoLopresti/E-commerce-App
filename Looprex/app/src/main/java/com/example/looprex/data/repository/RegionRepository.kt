package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.GeographyApi
import com.example.looprex.data.remote.dto.RegionDto

class RegionRepository(
    private val api: GeographyApi = RemoteModule.geographyApi
) {

    suspend fun getAllRegions(): Result<List<RegionDto>> = try {
        val response = api.getAllRegions()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getRegionById(regionId: Long): Result<RegionDto> = try {
        val response = api.getRegionById(regionId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createRegion(name: String): Result<RegionDto> = try {
        val newRegion = RegionDto(regionId = null, name = name)
        val response = api.createRegion(newRegion)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateRegion(regionId: Long, name: String): Result<RegionDto> = try {
        val updatedRegion = RegionDto(regionId = regionId, name = name)
        val response = api.updateRegion(regionId, updatedRegion)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteRegion(regionId: Long): Result<Unit> = try {
        val response = api.deleteRegion(regionId)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}