package com.example.looprex.data.repository

import com.example.looprex.data.local.model.comuna.ComunaDao
import com.example.looprex.data.local.model.comuna.ComunaEntity

class ComunaRepository(
    private val comunaDao: ComunaDao
) {

    suspend fun getAllComunas(): List<ComunaEntity> {
        return comunaDao.getAll()
    }

    suspend fun getComunaById(id: Long): ComunaEntity? {
        return comunaDao.getById(id)
    }

    suspend fun getComunasByRegion(regionId: Long): List<ComunaEntity> {
        return comunaDao.getByRegion(regionId)
    }
}