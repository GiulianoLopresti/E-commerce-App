package com.example.looprex.data.repository

import com.example.looprex.data.local.model.region.RegionDao
import com.example.looprex.data.local.model.region.RegionEntity

class RegionRepository(
    private val regionDao: RegionDao
) {

    suspend fun getAllRegions(): List<RegionEntity> {
        return regionDao.getAll()
    }

    suspend fun getRegionById(id: Long): RegionEntity? {
        return regionDao.getById(id)
    }

    suspend fun insertRegion(region: RegionEntity): Result<Long> {
        return try {
            val id = regionDao.insert(region)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateRegion(region: RegionEntity): Result<Unit> {
        return try {
            regionDao.update(region)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRegion(region: RegionEntity): Result<Unit> {
        return try {
            regionDao.delete(region)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}