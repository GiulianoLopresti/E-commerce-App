package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.GeographyApi
import com.example.looprex.data.remote.dto.ComunaDto
import com.example.looprex.data.remote.dto.RegionDto

class ComunaRepository(
    private val api: GeographyApi = RemoteModule.geographyApi
) {

    suspend fun getAllComunas(): Result<List<ComunaDto>> = try {
        val response = api.getAllComunas()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getComunaById(comunaId: Long): Result<ComunaDto> = try {
        val response = api.getComunaById(comunaId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getComunasByRegion(regionId: Long): Result<List<ComunaDto>> = try {
        val response = api.getComunasByRegion(regionId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createComuna(name: String, regionId: Long): Result<ComunaDto> = try {
        val region = RegionDto(regionId = regionId, name = "")
        val newComuna = ComunaDto(
            comunaId = null,
            name = name,
            region = region
        )
        val response = api.createComuna(newComuna)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateComuna(comunaId: Long, name: String, regionId: Long): Result<ComunaDto> = try {
        val region = RegionDto(regionId = regionId, name = "")
        val updatedComuna = ComunaDto(
            comunaId = comunaId,
            name = name,
            region = region
        )
        val response = api.updateComuna(comunaId, updatedComuna)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteComuna(comunaId: Long): Result<Unit> = try {
        val response = api.deleteComuna(comunaId)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}