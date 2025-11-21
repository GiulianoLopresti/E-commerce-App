package com.example.looprex.data.remote.api

import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.dto.BuyDto
import com.example.looprex.data.remote.dto.DetailDto
import retrofit2.http.*

interface ShoppingApi {

    // ==================== BUYS ====================

    @GET("buys")
    suspend fun getAllBuys(): ApiResponse<List<BuyDto>>

    @GET("buys/{id}")
    suspend fun getBuyById(@Path("id") id: Long): ApiResponse<BuyDto>

    @GET("buys/order/{orderNumber}")
    suspend fun getBuyByOrderNumber(@Path("orderNumber") orderNumber: String): ApiResponse<BuyDto>

    @GET("buys/user/{userId}")
    suspend fun getBuysByUser(@Path("userId") userId: Long): ApiResponse<List<BuyDto>>

    @GET("buys/status/{statusId}")
    suspend fun getBuysByStatus(@Path("statusId") statusId: Long): ApiResponse<List<BuyDto>>

    @POST("buys")
    suspend fun createBuy(@Body buy: BuyDto): ApiResponse<BuyDto>

    @PUT("buys/{id}")
    suspend fun updateBuy(
        @Path("id") id: Long,
        @Body buy: BuyDto
    ): ApiResponse<BuyDto>

    @DELETE("buys/{id}")
    suspend fun deleteBuy(@Path("id") id: Long): ApiResponse<Unit>

    // ==================== DETAILS ====================

    @GET("details")
    suspend fun getAllDetails(): ApiResponse<List<DetailDto>>

    @GET("details/{id}")
    suspend fun getDetailById(@Path("id") id: Long): ApiResponse<DetailDto>

    @GET("details/buy/{buyId}")
    suspend fun getDetailsByBuy(@Path("buyId") buyId: Long): ApiResponse<List<DetailDto>>

    @GET("details/product/{productId}")
    suspend fun getDetailsByProduct(@Path("productId") productId: Long): ApiResponse<List<DetailDto>>

    @POST("details")
    suspend fun createDetail(@Body detail: DetailDto): ApiResponse<DetailDto>

    @PUT("details/{id}")
    suspend fun updateDetail(
        @Path("id") id: Long,
        @Body detail: DetailDto
    ): ApiResponse<DetailDto>

    @DELETE("details/{id}")
    suspend fun deleteDetail(@Path("id") id: Long): ApiResponse<Unit>
}