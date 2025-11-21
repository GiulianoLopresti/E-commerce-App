package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BuyDto(
    @SerializedName("buy_id")
    val buyId: Long? = null,

    @SerializedName("order_number")
    val orderNumber: String,

    @SerializedName("buy_date")
    val buyDate: Long,

    @SerializedName("subtotal")
    val subtotal: Int,

    @SerializedName("iva")
    val iva: Int,

    @SerializedName("shipping")
    val shipping: Int,

    @SerializedName("total")
    val total: Int,

    @SerializedName("payment_method")
    val paymentMethod: String,

    @SerializedName("status_id")
    val statusId: Long,

    @SerializedName("address_id")
    val addressId: Long,

    @SerializedName("user_id")
    val userId: Long
)