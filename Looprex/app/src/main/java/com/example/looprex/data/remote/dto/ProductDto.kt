package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProductDto(
    @SerializedName("productId")
    val productId: Long? = null,

    @SerializedName("stock")
    val stock: Int,

    @SerializedName("productPhoto")
    val productPhoto: String? = null,

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("statusId")
    val statusId: Long,

    @SerializedName("categoryId")
    val categoryId: Long,

    @SerializedName("category")
    val category: CategoryDto,  // Anidado

    @SerializedName("status")
    val status: StatusDto  // Anidado
)