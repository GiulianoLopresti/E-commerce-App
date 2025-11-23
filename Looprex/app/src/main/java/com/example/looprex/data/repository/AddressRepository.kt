package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.GeographyApi
import com.example.looprex.data.remote.dto.AddressDto
import com.example.looprex.data.remote.dto.ComunaDto
import com.example.looprex.data.remote.dto.RegionDto

class AddressRepository(
    private val api: GeographyApi = RemoteModule.geographyApi
) {

    suspend fun getAllAddresses(): Result<List<AddressDto>> = try {
        val response = api.getAllAddresses()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getAddressById(addressId: Long): Result<AddressDto> = try {
        val response = api.getAddressById(addressId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getAddressesByUserId(userId: Long): Result<List<AddressDto>> = try {
        val response = api.getAddressesByUserId(userId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createAddress(
        street: String,
        number: String,
        userId: Long,
        comunaId: Long
    ): Result<AddressDto> = try {
        // Para crear, el backend necesita el objeto comuna completo
        // pero solo con el ID es suficiente (el backend lo buscará)
        val comuna = ComunaDto(
            comunaId = comunaId,
            name = "",
            region = RegionDto(regionId = null, name = "")
        )

        val newAddress = AddressDto(
            addressId = null,
            street = street,
            number = number,
            userId = userId,
            comuna = comuna
        )

        val response = api.createAddress(newAddress)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateAddress(
        addressId: Long,
        street: String,
        number: String,
        comunaId: Long
    ): Result<AddressDto> {
        return try {
            val comuna = ComunaDto(
                comunaId = comunaId,
                name = "",
                region = RegionDto(regionId = null, name = "")
            )

            // Para actualizar, necesitamos el userId existente
            // Primero obtenemos la dirección actual
            val currentResponse = api.getAddressById(addressId)
            if (!currentResponse.success || currentResponse.data == null) {
                return Result.failure(Exception("Dirección no encontrada"))
            }

            val updatedAddress = AddressDto(
                addressId = addressId,
                street = street,
                number = number,
                userId = currentResponse.data.userId,
                comuna = comuna
            )

            val response = api.updateAddress(addressId, updatedAddress)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: Long): Result<Unit> = try {
        val response = api.deleteAddress(addressId)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}