package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.ProductsApi
import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.StatusDto

class ProductRepository(
    private val api: ProductsApi = RemoteModule.productsApi
) {
    suspend fun getAllProducts(): Result<List<ProductDto>> = try {
        val response = api.getAllProducts()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getProductById(productId: Long): Result<ProductDto> = try {
        val response = api.getProductById(productId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getProductsByCategory(categoryId: Long): Result<List<ProductDto>> = try {
        val response = api.getProductsByCategory(categoryId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun searchProducts(query: String): Result<List<ProductDto>> = try {
        val response = api.searchProducts(query)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createProduct(
        name: String,
        description: String,
        price: Int,
        stock: Int,
        productPhoto: String?,
        categoryId: Long,
        statusId: Long
    ): Result<ProductDto> = try {
        // Crear DTOs mínimos para la estructura anidada requerida por el backend
        val categoryDto = CategoryDto(categoryId = categoryId, name = "")
        val statusDto = StatusDto(statusId = statusId, name = "")

        val newProduct = ProductDto(
            productId = null,
            name = name,
            description = description,
            price = price,
            stock = stock,
            productPhoto = productPhoto,
            categoryId = categoryId,
            statusId = statusId,
            category = categoryDto,
            status = statusDto
        )

        val response = api.createProduct(newProduct)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateProduct(
        productId: Long,
        name: String,
        description: String,
        price: Int,
        stock: Int,
        productPhoto: String?,
        categoryId: Long,
        statusId: Long
    ): Result<ProductDto> = try {
        // Crear DTOs mínimos para la estructura anidada
        val categoryDto = CategoryDto(categoryId = categoryId, name = "")
        val statusDto = StatusDto(statusId = statusId, name = "")

        val updatedProduct = ProductDto(
            productId = productId,
            name = name,
            description = description,
            price = price,
            stock = stock,
            productPhoto = productPhoto,
            categoryId = categoryId,
            statusId = statusId,
            category = categoryDto,
            status = statusDto
        )

        val response = api.updateProduct(productId, updatedProduct)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteProduct(productId: Long): Result<Unit> = try {
        val response = api.deleteProduct(productId)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}