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
}