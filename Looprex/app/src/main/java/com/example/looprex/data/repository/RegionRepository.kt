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
}