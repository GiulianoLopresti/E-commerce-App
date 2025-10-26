package com.example.looprex.data.repository

import com.example.looprex.data.local.model.product.ProductDao
import com.example.looprex.data.local.model.product.ProductEntity

class ProductRepository(
    private val productDao: ProductDao
) {

    suspend fun getAllProducts(): List<ProductEntity> {
        return productDao.getAll()
    }

    suspend fun getProductById(id: Long): ProductEntity? {
        return productDao.getById(id)
    }

    suspend fun getProductsByCategory(categoryId: Long): List<ProductEntity> {
        return productDao.getByCategory(categoryId)
    }

    suspend fun searchProducts(query: String): List<ProductEntity> {
        return productDao.searchByName(query)
    }

    suspend fun insertProduct(product: ProductEntity): Result<Long> {
        return try {
            val id = productDao.insert(product)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduct(product: ProductEntity): Result<Unit> {
        return try {
            productDao.update(product)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(product: ProductEntity): Result<Unit> {
        return try {
            productDao.delete(product)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}