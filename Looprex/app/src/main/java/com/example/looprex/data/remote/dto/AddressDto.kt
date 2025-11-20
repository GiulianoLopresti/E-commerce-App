package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AddressDto(
    @SerializedName("addressId")
    val addressId: Long? = null,

    @SerializedName("street")
    val street: String,

    @SerializedName("number")
    val number: String,

    @SerializedName("userId")
    val userId: Long,

    @SerializedName("comuna")
    val comuna: ComunaDto  // Objeto completo con región incluida
)