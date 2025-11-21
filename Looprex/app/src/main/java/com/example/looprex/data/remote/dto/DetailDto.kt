package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DetailDto(
    @SerializedName("detail_id")
    val detailId: Long? = null,

    @SerializedName("buy_id")
    val buyId: Long,

    @SerializedName("product_id")
    val productId: Long,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("unit_price")
    val unitPrice: Int,

    @SerializedName("subtotal")
    val subtotal: Int
)