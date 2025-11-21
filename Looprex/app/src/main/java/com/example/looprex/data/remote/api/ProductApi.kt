package com.example.looprex.data.remote.api

import com.example.looprex.data.remote.dto.ApiResponse
import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.StatusDto
import retrofit2.http.*

interface ProductsApi {

    // ========== CATEGORIES ==========

    @GET("categories")
    suspend fun getAllCategories(): ApiResponse<List<CategoryDto>>

    @GET("categories/{id}")
    suspend fun getCategoryById(@Path("id") categoryId: Long): ApiResponse<CategoryDto>

    @POST("categories")
    suspend fun createCategory(@Body category: CategoryDto): ApiResponse<CategoryDto>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") categoryId: Long,
        @Body category: CategoryDto
    ): ApiResponse<CategoryDto>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") categoryId: Long): ApiResponse<Unit>

    // ========== PRODUCTS ==========

    @GET("products")
    suspend fun getAllProducts(): ApiResponse<List<ProductDto>>

    @GET("products/{id}")
    suspend fun getProductById(@Path("id") productId: Long): ApiResponse<ProductDto>

    @GET("products/category/{categoryId}")
    suspend fun getProductsByCategory(@Path("categoryId") categoryId: Long): ApiResponse<List<ProductDto>>

    @GET("products/search")
    suspend fun searchProducts(@Query("query") query: String): ApiResponse<List<ProductDto>>

    @POST("products")
    suspend fun createProduct(@Body product: ProductDto): ApiResponse<ProductDto>

    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") productId: Long,
        @Body product: ProductDto
    ): ApiResponse<ProductDto>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") productId: Long): ApiResponse<Unit>

    // ========== STATUSES ==========

    @GET("statuses")
    suspend fun getAllStatuses(): ApiResponse<List<StatusDto>>

    @GET("statuses/{id}")
    suspend fun getStatusById(@Path("id") statusId: Long): ApiResponse<StatusDto>
}