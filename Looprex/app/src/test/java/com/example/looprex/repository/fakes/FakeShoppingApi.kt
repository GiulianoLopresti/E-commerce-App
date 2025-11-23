package com.example.looprex.repository.fakes

import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.api.ShoppingApi
import com.example.looprex.data.remote.dto.BuyDto
import com.example.looprex.data.remote.dto.DetailDto

/**
 * Fake implementation de ShoppingApi para testing.
 * Maneja Buys (Compras) y Details (Detalles de compra).
 */
class FakeShoppingApi : ShoppingApi {

    // ========== DATOS EN MEMORIA ==========
    private val buys = mutableListOf<BuyDto>()
    private val details = mutableListOf<DetailDto>()

    private var nextBuyId = 1L
    private var nextDetailId = 1L
    private var orderNumberCounter = 1000

    // ========== FLAGS PARA ERRORES ==========
    var shouldReturnError = false
    var errorMessage = "Error simulado"
    var errorCode = 500

    init {
        // Compra de prueba
        val buy1 = BuyDto(
            buyId = nextBuyId++,
            orderNumber = "ORD-${orderNumberCounter++}",
            buyDate = System.currentTimeMillis(),
            subtotal = 500000,
            iva = 95000,
            shipping = 5000,
            total = 600000,
            paymentMethod = "Tarjeta de Crédito",
            statusId = 1L, // Pendiente
            addressId = 1L,
            userId = 1L
        )
        buys.add(buy1)

        // Detalles de la compra 1
        details.add(
            DetailDto(
                detailId = nextDetailId++,
                buyId = buy1.buyId!!,
                productId = 1L,
                quantity = 1,
                unitPrice = 500000,
                subtotal = 500000
            )
        )
    }

    // ========== BUYS ==========

    override suspend fun getAllBuys(): ApiResponse<List<BuyDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Compras obtenidas",
            data = buys.toList(),
            count = buys.size
        )
    }

    override suspend fun getBuyById(id: Long): ApiResponse<BuyDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val buy = buys.find { it.buyId == id }

        return if (buy != null) {
            ApiResponse(true, 200, "Compra encontrada", buy)
        } else {
            ApiResponse(false, 404, "Compra no encontrada", null)
        }
    }

    override suspend fun getBuyByOrderNumber(orderNumber: String): ApiResponse<BuyDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val buy = buys.find { it.orderNumber == orderNumber }

        return if (buy != null) {
            ApiResponse(true, 200, "Compra encontrada", buy)
        } else {
            ApiResponse(false, 404, "Compra no encontrada", null)
        }
    }

    override suspend fun getBuysByUser(userId: Long): ApiResponse<List<BuyDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = buys.filter { it.userId == userId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Compras del usuario obtenidas",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun getBuysByStatus(statusId: Long): ApiResponse<List<BuyDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = buys.filter { it.statusId == statusId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Compras filtradas por estado",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun createBuy(buy: BuyDto): ApiResponse<BuyDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val orderNumber = "ORD-${orderNumberCounter++}"
        val newBuy = buy.copy(
            buyId = nextBuyId++,
            orderNumber = orderNumber
        )
        buys.add(newBuy)

        return ApiResponse(true, 201, "Compra creada", newBuy)
    }

    override suspend fun updateBuy(id: Long, buy: BuyDto): ApiResponse<BuyDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = buys.indexOfFirst { it.buyId == id }

        return if (index != -1) {
            val updated = buy.copy(buyId = id)
            buys[index] = updated
            ApiResponse(true, 200, "Compra actualizada", updated)
        } else {
            ApiResponse(false, 404, "Compra no encontrada", null)
        }
    }

    override suspend fun deleteBuy(id: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = buys.removeIf { it.buyId == id }

        return if (removed) {
            ApiResponse(true, 200, "Compra eliminada", Unit)
        } else {
            ApiResponse(false, 404, "Compra no encontrada", null)
        }
    }

    // ========== DETAILS ==========

    override suspend fun getAllDetails(): ApiResponse<List<DetailDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Detalles obtenidos",
            data = details.toList(),
            count = details.size
        )
    }

    override suspend fun getDetailById(id: Long): ApiResponse<DetailDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val detail = details.find { it.detailId == id }

        return if (detail != null) {
            ApiResponse(true, 200, "Detalle encontrado", detail)
        } else {
            ApiResponse(false, 404, "Detalle no encontrado", null)
        }
    }

    override suspend fun getDetailsByBuy(buyId: Long): ApiResponse<List<DetailDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = details.filter { it.buyId == buyId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Detalles de la compra obtenidos",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun getDetailsByProduct(productId: Long): ApiResponse<List<DetailDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = details.filter { it.productId == productId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Detalles del producto obtenidos",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun createDetail(detail: DetailDto): ApiResponse<DetailDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val newDetail = detail.copy(detailId = nextDetailId++)
        details.add(newDetail)

        return ApiResponse(true, 201, "Detalle creado", newDetail)
    }

    override suspend fun updateDetail(id: Long, detail: DetailDto): ApiResponse<DetailDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = details.indexOfFirst { it.detailId == id }

        return if (index != -1) {
            val updated = detail.copy(detailId = id)
            details[index] = updated
            ApiResponse(true, 200, "Detalle actualizado", updated)
        } else {
            ApiResponse(false, 404, "Detalle no encontrado", null)
        }
    }

    override suspend fun deleteDetail(id: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = details.removeIf { it.detailId == id }

        return if (removed) {
            ApiResponse(true, 200, "Detalle eliminado", Unit)
        } else {
            ApiResponse(false, 404, "Detalle no encontrado", null)
        }
    }

    // ========== MÉTODOS HELPER ==========

    fun reset() {
        buys.clear()
        details.clear()
        nextBuyId = 1L
        nextDetailId = 1L
        orderNumberCounter = 1000
        shouldReturnError = false
    }

    fun getBuyCount(): Int = buys.size
    fun getDetailCount(): Int = details.size

    fun addBuy(buy: BuyDto) {
        buys.add(buy)
    }

    fun addDetail(detail: DetailDto) {
        details.add(detail)
    }
}