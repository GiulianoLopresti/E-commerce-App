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

    suspend fun insertComuna(comuna: ComunaEntity): Result<Long> {
        return try {
            val id = comunaDao.insert(comuna)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateComuna(comuna: ComunaEntity): Result<Unit> {
        return try {
            comunaDao.update(comuna)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteComuna(comuna: ComunaEntity): Result<Unit> {
        return try {
            comunaDao.delete(comuna)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}