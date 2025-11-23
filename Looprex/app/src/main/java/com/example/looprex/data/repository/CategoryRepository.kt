package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.ProductsApi
import com.example.looprex.data.remote.dto.CategoryDto

class CategoryRepository(
    private val api: ProductsApi = RemoteModule.productsApi
) {

    suspend fun getAllCategories(): Result<List<CategoryDto>> = try {
        val response = api.getAllCategories()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getCategoryById(categoryId: Long): Result<CategoryDto> = try {
        val response = api.getCategoryById(categoryId)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createCategory(name: String): Result<CategoryDto> = try {
        val newCategory = CategoryDto(categoryId = null, name = name)
        val response = api.createCategory(newCategory)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateCategory(categoryId: Long, name: String): Result<CategoryDto> = try {
        val updatedCategory = CategoryDto(categoryId = categoryId, name = name)
        val response = api.updateCategory(categoryId, updatedCategory)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteCategory(categoryId: Long): Result<Unit> = try {
        val response = api.deleteCategory(categoryId)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}