package com.example.looprex.data.remote.api

import com.example.looprex.data.remote.dto.AddressDto
import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.dto.ComunaDto
import com.example.looprex.data.remote.dto.RegionDto
import retrofit2.http.*

interface GeographyApi {

    // REGIONS
    @GET("regions")
    suspend fun getAllRegions(): ApiResponse<List<RegionDto>>

    @GET("regions/{id}")
    suspend fun getRegionById(@Path("id") regionId: Long): ApiResponse<RegionDto>

    @POST("regions")
    suspend fun createRegion(@Body region: RegionDto): ApiResponse<RegionDto>

    @PUT("regions/{id}")
    suspend fun updateRegion(
        @Path("id") regionId: Long,
        @Body region: RegionDto
    ): ApiResponse<RegionDto>

    @DELETE("regions/{id}")
    suspend fun deleteRegion(@Path("id") regionId: Long): ApiResponse<Unit>

    // COMUNAS
    @GET("comunas")
    suspend fun getAllComunas(): ApiResponse<List<ComunaDto>>

    @GET("comunas/{id}")
    suspend fun getComunaById(@Path("id") comunaId: Long): ApiResponse<ComunaDto>

    @GET("comunas/region/{regionId}")
    suspend fun getComunasByRegion(@Path("regionId") regionId: Long): ApiResponse<List<ComunaDto>>

    @POST("comunas")
    suspend fun createComuna(@Body comuna: ComunaDto): ApiResponse<ComunaDto>

    @PUT("comunas/{id}")
    suspend fun updateComuna(
        @Path("id") comunaId: Long,
        @Body comuna: ComunaDto
    ): ApiResponse<ComunaDto>

    @DELETE("comunas/{id}")
    suspend fun deleteComuna(@Path("id") comunaId: Long): ApiResponse<Unit>

    // ADDRESSES
    @GET("addresses")
    suspend fun getAllAddresses(): ApiResponse<List<AddressDto>>

    @GET("addresses/{id}")
    suspend fun getAddressById(@Path("id") addressId: Long): ApiResponse<AddressDto>

    @GET("addresses/user/{userId}")
    suspend fun getAddressesByUserId(@Path("userId") userId: Long): ApiResponse<List<AddressDto>>

    @POST("addresses")
    suspend fun createAddress(@Body address: AddressDto): ApiResponse<AddressDto>

    @PUT("addresses/{id}")
    suspend fun updateAddress(
        @Path("id") addressId: Long,
        @Body address: AddressDto
    ): ApiResponse<AddressDto>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") addressId: Long): ApiResponse<Unit>
}