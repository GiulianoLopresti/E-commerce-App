package com.example.looprex.repository.fakes

import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.api.ProductsApi
import com.example.looprex.data.remote.dto.CategoryDto
import com.example.looprex.data.remote.dto.ProductDto
import com.example.looprex.data.remote.dto.StatusDto

/**
 * Fake implementation de ProductsApi para testing.
 * Maneja Categories, Products y Statuses.
 */
class FakeProductsApi : ProductsApi {

    // ========== DATOS EN MEMORIA ==========
    private val categories = mutableListOf<CategoryDto>()
    private val products = mutableListOf<ProductDto>()
    private val statuses = mutableListOf<StatusDto>()

    private var nextCategoryId = 1L
    private var nextProductId = 1L
    private var nextStatusId = 1L

    // ========== FLAGS PARA ERRORES ==========
    var shouldReturnError = false
    var errorMessage = "Error simulado"
    var errorCode = 500

    init {
        // Statuses de prueba
        statuses.add(StatusDto(statusId = nextStatusId++, name = "Activo"))
        statuses.add(StatusDto(statusId = nextStatusId++, name = "Inactivo"))
        statuses.add(StatusDto(statusId = nextStatusId++, name = "Pendiente"))
        statuses.add(StatusDto(statusId = nextStatusId++, name = "En envío"))
        statuses.add(StatusDto(statusId = nextStatusId++, name = "Completado"))

        // Categories de prueba
        categories.add(CategoryDto(categoryId = nextCategoryId++, name = "Electrónica"))
        categories.add(CategoryDto(categoryId = nextCategoryId++, name = "Ropa"))
        categories.add(CategoryDto(categoryId = nextCategoryId++, name = "Hogar"))

        // Products de prueba
        val activeStatus = statuses[0]
        val electronicsCategory = categories[0]

        products.add(
            ProductDto(
                productId = nextProductId++,
                name = "Laptop HP",
                description = "Laptop HP 15 pulgadas",
                price = 500000,
                stock = 10,
                productPhoto = null,
                categoryId = electronicsCategory.categoryId!!,
                statusId = activeStatus.statusId!!,
                category = electronicsCategory,
                status = activeStatus
            )
        )
        products.add(
            ProductDto(
                productId = nextProductId++,
                name = "Mouse Logitech",
                description = "Mouse inalámbrico",
                price = 25000,
                stock = 50,
                productPhoto = null,
                categoryId = electronicsCategory.categoryId!!,
                statusId = activeStatus.statusId!!,
                category = electronicsCategory,
                status = activeStatus
            )
        )
    }

    // ========== CATEGORIES ==========

    override suspend fun getAllCategories(): ApiResponse<List<CategoryDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Categorías obtenidas",
            data = categories.toList(),
            count = categories.size
        )
    }

    override suspend fun getCategoryById(categoryId: Long): ApiResponse<CategoryDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val category = categories.find { it.categoryId == categoryId }

        return if (category != null) {
            ApiResponse(true, 200, "Categoría encontrada", category)
        } else {
            ApiResponse(false, 404, "Categoría no encontrada", null)
        }
    }

    override suspend fun createCategory(category: CategoryDto): ApiResponse<CategoryDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        // Validar nombre duplicado
        if (categories.any { it.name.equals(category.name, ignoreCase = true) }) {
            return ApiResponse(false, 400, "La categoría ya existe", null)
        }

        val newCategory = category.copy(categoryId = nextCategoryId++)
        categories.add(newCategory)

        return ApiResponse(true, 201, "Categoría creada", newCategory)
    }

    override suspend fun updateCategory(
        categoryId: Long,
        category: CategoryDto
    ): ApiResponse<CategoryDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = categories.indexOfFirst { it.categoryId == categoryId }

        return if (index != -1) {
            val updated = category.copy(categoryId = categoryId)
            categories[index] = updated
            ApiResponse(true, 200, "Categoría actualizada", updated)
        } else {
            ApiResponse(false, 404, "Categoría no encontrada", null)
        }
    }

    override suspend fun deleteCategory(categoryId: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = categories.removeIf { it.categoryId == categoryId }

        return if (removed) {
            ApiResponse(true, 200, "Categoría eliminada", Unit)
        } else {
            ApiResponse(false, 404, "Categoría no encontrada", null)
        }
    }

    // ========== PRODUCTS ==========

    override suspend fun getAllProducts(): ApiResponse<List<ProductDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Productos obtenidos",
            data = products.toList(),
            count = products.size
        )
    }

    override suspend fun getProductById(productId: Long): ApiResponse<ProductDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val product = products.find { it.productId == productId }

        return if (product != null) {
            ApiResponse(true, 200, "Producto encontrado", product)
        } else {
            ApiResponse(false, 404, "Producto no encontrado", null)
        }
    }

    override suspend fun getProductsByCategory(categoryId: Long): ApiResponse<List<ProductDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = products.filter { it.categoryId == categoryId }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Productos filtrados",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun searchProducts(query: String): ApiResponse<List<ProductDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val filtered = products.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Búsqueda completada",
            data = filtered,
            count = filtered.size
        )
    }

    override suspend fun createProduct(product: ProductDto): ApiResponse<ProductDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val newProduct = product.copy(productId = nextProductId++)
        products.add(newProduct)

        return ApiResponse(true, 201, "Producto creado", newProduct)
    }

    override suspend fun updateProduct(
        productId: Long,
        product: ProductDto
    ): ApiResponse<ProductDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val index = products.indexOfFirst { it.productId == productId }

        return if (index != -1) {
            val updated = product.copy(productId = productId)
            products[index] = updated
            ApiResponse(true, 200, "Producto actualizado", updated)
        } else {
            ApiResponse(false, 404, "Producto no encontrado", null)
        }
    }

    override suspend fun deleteProduct(productId: Long): ApiResponse<Unit> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val removed = products.removeIf { it.productId == productId }

        return if (removed) {
            ApiResponse(true, 200, "Producto eliminado", Unit)
        } else {
            ApiResponse(false, 404, "Producto no encontrado", null)
        }
    }

    // ========== STATUSES ==========

    override suspend fun getAllStatuses(): ApiResponse<List<StatusDto>> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Estados obtenidos",
            data = statuses.toList(),
            count = statuses.size
        )
    }

    override suspend fun getStatusById(statusId: Long): ApiResponse<StatusDto> {
        if (shouldReturnError) {
            return ApiResponse(false, errorCode, errorMessage, null)
        }

        val status = statuses.find { it.statusId == statusId }

        return if (status != null) {
            ApiResponse(true, 200, "Estado encontrado", status)
        } else {
            ApiResponse(false, 404, "Estado no encontrado", null)
        }
    }

    // ========== MÉTODOS HELPER ==========

    fun reset() {
        categories.clear()
        products.clear()
        statuses.clear()
        nextCategoryId = 1L
        nextProductId = 1L
        nextStatusId = 1L
        shouldReturnError = false
    }

    fun getCategoryCount(): Int = categories.size
    fun getProductCount(): Int = products.size
    fun getStatusCount(): Int = statuses.size

    fun addCategory(category: CategoryDto) {
        categories.add(category)
    }

    fun addProduct(product: ProductDto) {
        products.add(product)
    }

    fun addStatus(status: StatusDto) {
        statuses.add(status)
    }
}