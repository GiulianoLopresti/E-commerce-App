package com.example.looprex.repository.fakes

import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.api.GeographyApi
import com.example.looprex.data.remote.dto.AddressDto
import com.example.looprex.data.remote.dto.ComunaDto
import com.example.looprex.data.remote.dto.RegionDto

/**
 * Fake implementation de GeographyApi para testing.
 * Maneja Regions, Comunas y Addresses.
 */
class FakeGeographyApi : GeographyApi {

    // ========== DATOS EN MEMORIA ==========
    private val regions = mutableListOf<RegionDto>()
    private val comunas = mutableListOf<ComunaDto>()
    private val addresses = mutableListOf<AddressDto>()

    private var nextRegionId = 1L
    private var nextComunaId = 1L
    private var nextAddressId = 1L

    // ========== FLAGS PARA ERRORES ==========
    var shouldReturnError = false
    var errorMessage = "Error simulado"
    var errorCode = 500

    init {
        // Regiones de prueba
        val rm = RegionDto(regionId = nextRegionId++, name = "Región Metropolitana")
        val valparaiso = RegionDto(regionId = nextRegionId++, name = "Valparaíso")

        regions.add(rm)
        regions.add(valparaiso)

        // Comunas de prueba
        comunas.add(ComunaDto(comunaId = nextComunaId++, name = "Santiago", region = rm))
        comunas.add(ComunaDto(comunaId = nextComunaId++, name = "Providencia", region = rm))
        comunas.add(ComunaDto(comunaId = nextComunaId++, name = "Las Condes", region = rm))
        comunas.add(ComunaDto(comunaId = nextComunaId++, name = "Viña del Mar", region = valparaiso))
        comunas.add(ComunaDto(comunaId = nextComunaId++, name = "Valparaíso", region = valparaiso))

        // Direcciones de prueba
        addresses.add(
            AddressDto(
                addressId = nextAddressId++,
                street = "Av. Providencia",
                number = "1234",
                userId = 1L,
                comuna = comunas[1] // Providencia
            )
        )
    }

    // ========== REGIONS ==========

    override suspend fun getAllRegions(): ApiResponse<List<RegionDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Regiones obtenidas",
            data = regions.toList(),
            count = regions.size
        )
    }

    override suspend fun getRegionById(regionId: Long): ApiResponse<RegionDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val region = regions.find { it.regionId == regionId }

        return if (region != null) {
            ApiResponse(true, 200, "Región encontrada", region)
        } else {
            ApiResponse(false, 404, "Región no encontrada", null)
        }
    }

    override suspend fun createRegion(region: RegionDto): ApiResponse<RegionDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        // Validar nombre duplicado
        if (regions.any { it.name.equals(region.name, ignoreCase = true) }) {
            return ApiResponse(false, 400, "La región ya existe", null)
        }

        val newRegion = region.copy(regionId = nextRegionId++)
        regions.add(newRegion)

        return ApiResponse(true, 201, "Región creada", newRegion)
    }

    override suspend fun updateRegion(
        regionId: Long,
        region: RegionDto
    ): ApiResponse<RegionDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = regions.indexOfFirst { it.regionId == regionId }

        return if (index != -1) {
            val updated = region.copy(regionId = regionId)
            regions[index] = updated
            ApiResponse(true, 200, "Región actualizada", updated)
        } else {
            ApiResponse(false, 404, "Región no encontrada", null)
        }
    }

    override suspend fun deleteRegion(regionId: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = regions.removeIf { it.regionId == regionId }

        return if (removed) {
            ApiResponse(true, 200, "Región eliminada", Unit)
        } else {
            ApiResponse(false, 404, "Región no encontrada", null)
        }
    }

    // ========== COMUNAS ==========

    override suspend fun getAllComunas(): ApiResponse<List<ComunaDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Comunas obtenidas",
            data = comunas.toList(),
            count = comunas.size
        )
    }

    override suspend fun getComunaById(comunaId: Long): ApiResponse<ComunaDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val comuna = comunas.find { it.comunaId == comunaId }

        return if (comuna != null) {
            ApiResponse(true, 200, "Comuna encontrada", comuna)
        } else {
            ApiResponse(false, 404, "Comuna no encontrada", null)
        }
    }

    override suspend fun getComunasByRegion(regionId: Long): ApiResponse<List<ComunaDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = comunas.filter { it.region.regionId == regionId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Comunas filtradas",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun createComuna(comuna: ComunaDto): ApiResponse<ComunaDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val newComuna = comuna.copy(comunaId = nextComunaId++)
        comunas.add(newComuna)

        return ApiResponse(true, 201, "Comuna creada", newComuna)
    }

    override suspend fun updateComuna(
        comunaId: Long,
        comuna: ComunaDto
    ): ApiResponse<ComunaDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = comunas.indexOfFirst { it.comunaId == comunaId }

        return if (index != -1) {
            val updated = comuna.copy(comunaId = comunaId)
            comunas[index] = updated
            ApiResponse(true, 200, "Comuna actualizada", updated)
        } else {
            ApiResponse(false, 404, "Comuna no encontrada", null)
        }
    }

    override suspend fun deleteComuna(comunaId: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = comunas.removeIf { it.comunaId == comunaId }

        return if (removed) {
            ApiResponse(true, 200, "Comuna eliminada", Unit)
        } else {
            ApiResponse(false, 404, "Comuna no encontrada", null)
        }
    }

    // ========== ADDRESSES ==========

    override suspend fun getAllAddresses(): ApiResponse<List<AddressDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Direcciones obtenidas",
            data = addresses.toList(),
            count = addresses.size
        )
    }

    override suspend fun getAddressById(addressId: Long): ApiResponse<AddressDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val address = addresses.find { it.addressId == addressId }

        return if (address != null) {
            ApiResponse(true, 200, "Dirección encontrada", address)
        } else {
            ApiResponse(false, 404, "Dirección no encontrada", null)
        }
    }

    override suspend fun getAddressesByUserId(userId: Long): ApiResponse<List<AddressDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = addresses.filter { it.userId == userId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Direcciones del usuario obtenidas",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun createAddress(address: AddressDto): ApiResponse<AddressDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val newAddress = address.copy(addressId = nextAddressId++)
        addresses.add(newAddress)

        return ApiResponse(true, 201, "Dirección creada", newAddress)
    }

    override suspend fun updateAddress(
        addressId: Long,
        address: AddressDto
    ): ApiResponse<AddressDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = addresses.indexOfFirst { it.addressId == addressId }

        return if (index != -1) {
            val updated = address.copy(addressId = addressId)
            addresses[index] = updated
            ApiResponse(true, 200, "Dirección actualizada", updated)
        } else {
            ApiResponse(false, 404, "Dirección no encontrada", null)
        }
    }

    override suspend fun deleteAddress(addressId: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = addresses.removeIf { it.addressId == addressId }

        return if (removed) {
            ApiResponse(true, 200, "Dirección eliminada", Unit)
        } else {
            ApiResponse(false, 404, "Dirección no encontrada", null)
        }
    }

    // ========== MÉTODOS HELPER ==========

    fun reset() {
        regions.clear()
        comunas.clear()
        addresses.clear()
        nextRegionId = 1L
        nextComunaId = 1L
        nextAddressId = 1L
        shouldReturnError = false
    }

    fun getRegionCount(): Int = regions.size
    fun getComunaCount(): Int = comunas.size
    fun getAddressCount(): Int = addresses.size

    fun addRegion(region: RegionDto) {
        regions.add(region)
    }

    fun addComuna(comuna: ComunaDto) {
        comunas.add(comuna)
    }

    fun addAddress(address: AddressDto) {
        addresses.add(address)
    }
}