package com.example.looprex.data.repository

import com.example.looprex.data.local.model.category.CategoryDao
import com.example.looprex.data.local.model.category.CategoryEntity

class CategoryRepository(
    private val categoryDao: CategoryDao
) {

    suspend fun getAllCategories(): List<CategoryEntity> {
        return categoryDao.getAll()
    }

    suspend fun getCategoryById(id: Long): CategoryEntity? {
        return categoryDao.getById(id)
    }

    suspend fun insertCategory(category: CategoryEntity): Result<Long> {
        return try {
            val id = categoryDao.insert(category)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCategory(category: CategoryEntity): Result<Unit> {
        return try {
            categoryDao.update(category)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(category: CategoryEntity): Result<Unit> {
        return try {
            categoryDao.delete(category)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}