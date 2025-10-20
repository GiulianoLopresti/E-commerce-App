package com.example.looprex.data.repository

import com.example.looprex.data.local.model.address.AddressDao
import com.example.looprex.data.local.model.address.AddressEntity

class AddressRepository(
    private val addressDao: AddressDao
) {

    suspend fun insertAddress(address: AddressEntity): Result<Long> {
        return try {
            val id = addressDao.insert(address)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAddress(address: AddressEntity): Result<Unit> {
        return try {
            addressDao.update(address)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(address: AddressEntity): Result<Unit> {
        return try {
            addressDao.delete(address)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAddressesByUser(userId: Long): List<AddressEntity> {
        return addressDao.getByUser(userId)
    }

    suspend fun getAddressById(id: Long): AddressEntity? {
        return addressDao.getById(id)
    }
}