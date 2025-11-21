package com.example.looprex.domain.validations

import com.example.looprex.data.repository.ProductRepository

class StockManager(
    private val productRepository: ProductRepository
) {

    suspend fun checkStockAvailability(productId: Long, requestedQuantity: Int): StockCheckResult {
        val productResult = productRepository.getProductById(productId)
        val product = productResult.getOrNull()
            ?: return StockCheckResult.ProductNotFound

        return when {
            product.stock <= 0 -> StockCheckResult.OutOfStock(product.name)
            product.stock < requestedQuantity -> StockCheckResult.InsufficientStock(
                productName = product.name,
                available = product.stock,
                requested = requestedQuantity
            )
            else -> StockCheckResult.Available(product.stock)
        }
    }

    suspend fun checkBulkStockAvailability(
        items: Map<Long, Int>
    ): BulkStockCheckResult {
        val errors = mutableListOf<StockCheckResult>()

        items.forEach { (productId, quantity) ->
            val result = checkStockAvailability(productId, quantity)
            if (result !is StockCheckResult.Available) {
                errors.add(result)
            }
        }

        return if (errors.isEmpty()) {
            BulkStockCheckResult.AllAvailable
        } else {
            BulkStockCheckResult.HasErrors(errors)
        }
    }

    suspend fun reduceStock(productId: Long, quantity: Int): StockOperationResult {
        return try {
            val productResult = productRepository.getProductById(productId)
            val product = productResult.getOrNull()
                ?: return StockOperationResult.Failure("Producto no encontrado")

            if (product.stock < quantity) {
                return StockOperationResult.Failure(
                    "Stock insuficiente. Disponible: ${product.stock}, Solicitado: $quantity"
                )
            }

            val newStock = product.stock - quantity

            val result = productRepository.updateProduct(
                productId = product.productId!!,
                name = product.name,
                description = product.description,
                price = product.price,
                stock = newStock,
                productPhoto = product.productPhoto,
                categoryId = product.categoryId,
                statusId = product.statusId
            )

            if (result.isSuccess) {
                StockOperationResult.Success(newStock)
            } else {
                StockOperationResult.Failure(
                    result.exceptionOrNull()?.message ?: "Error al actualizar stock"
                )
            }
        } catch (e: Exception) {
            StockOperationResult.Failure("Error crítico: ${e.message}")
        }
    }

    suspend fun increaseStock(productId: Long, quantity: Int): StockOperationResult {
        return try {
            val productResult = productRepository.getProductById(productId)
            val product = productResult.getOrNull()
                ?: return StockOperationResult.Failure("Producto no encontrado")

            val newStock = product.stock + quantity

            val result = productRepository.updateProduct(
                productId = product.productId!!,
                name = product.name,
                description = product.description,
                price = product.price,
                stock = newStock,
                productPhoto = product.productPhoto,
                categoryId = product.categoryId,
                statusId = product.statusId
            )

            if (result.isSuccess) {
                StockOperationResult.Success(newStock)
            } else {
                StockOperationResult.Failure(
                    result.exceptionOrNull()?.message ?: "Error al actualizar stock"
                )
            }
        } catch (e: Exception) {
            StockOperationResult.Failure("Error crítico: ${e.message}")
        }
    }

    suspend fun reduceBulkStock(items: Map<Long, Int>): BulkStockOperationResult {
        // 1. Primero validar todo
        val validationResult = checkBulkStockAvailability(items)

        if (validationResult is BulkStockCheckResult.HasErrors) {
            return BulkStockOperationResult.ValidationFailed(validationResult.errors)
        }

        // 2. GUARDAR los stocks originales ANTES de modificar
        val originalStocks = mutableMapOf<Long, Int>()
        items.keys.forEach { productId ->
            val productResult = productRepository.getProductById(productId)
            productResult.getOrNull()?.let { product ->
                originalStocks[productId] = product.stock
            }
        }

        // 3. Intentar actualizar todos
        val failures = mutableListOf<String>()
        val updated = mutableListOf<Pair<Long, Int>>()

        for ((productId, quantity) in items) {
            val result = reduceStock(productId, quantity)

            when (result) {
                is StockOperationResult.Success -> {
                    updated.add(productId to result.newStock)
                }
                is StockOperationResult.Failure -> {
                    failures.add("Producto $productId: ${result.message}")
                    // Si falla, revertir usando los stocks originales guardados
                    revertStockChanges(updated, originalStocks)
                    return BulkStockOperationResult.Failed(failures)
                }
            }
        }

        return BulkStockOperationResult.Success(updated)
    }

    private suspend fun revertStockChanges(
        changes: List<Pair<Long, Int>>,
        originalStocks: Map<Long, Int>
    ) {
        changes.forEach { (productId, _) ->
            val originalStock = originalStocks[productId] ?: return@forEach

            val productResult = productRepository.getProductById(productId)
            productResult.getOrNull()?.let { product ->
                // RESTAURAR el stock al valor original
                productRepository.updateProduct(
                    productId = product.productId!!,
                    name = product.name,
                    description = product.description,
                    price = product.price,
                    stock = originalStock,
                    productPhoto = product.productPhoto,
                    categoryId = product.categoryId,
                    statusId = product.statusId
                )
            }
        }
    }

    suspend fun increaseBulkStock(items: Map<Long, Int>): BulkStockOperationResult {
        val failures = mutableListOf<String>()
        val updated = mutableListOf<Pair<Long, Int>>()

        items.forEach { (productId, quantity) ->
            val result = increaseStock(productId, quantity)

            when (result) {
                is StockOperationResult.Success -> {
                    updated.add(productId to result.newStock)
                }
                is StockOperationResult.Failure -> {
                    failures.add("Producto $productId: ${result.message}")
                }
            }
        }

        return if (failures.isEmpty()) {
            BulkStockOperationResult.Success(updated)
        } else {
            BulkStockOperationResult.Failed(failures)
        }
    }
}


sealed class StockCheckResult {
    data class Available(val stock: Int) : StockCheckResult()
    data class InsufficientStock(
        val productName: String,
        val available: Int,
        val requested: Int
    ) : StockCheckResult()
    data class OutOfStock(val productName: String) : StockCheckResult()
    object ProductNotFound : StockCheckResult()
}

sealed class BulkStockCheckResult {
    object AllAvailable : BulkStockCheckResult()
    data class HasErrors(val errors: List<StockCheckResult>) : BulkStockCheckResult()
}

sealed class StockOperationResult {
    data class Success(val newStock: Int) : StockOperationResult()
    data class Failure(val message: String) : StockOperationResult()
}

sealed class BulkStockOperationResult {
    data class Success(val updated: List<Pair<Long, Int>>) : BulkStockOperationResult()
    data class Failed(val errors: List<String>) : BulkStockOperationResult()
    data class ValidationFailed(val errors: List<StockCheckResult>) : BulkStockOperationResult()
}