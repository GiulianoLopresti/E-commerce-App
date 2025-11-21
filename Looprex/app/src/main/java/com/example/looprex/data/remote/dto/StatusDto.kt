package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StatusDto(
    @SerializedName("statusId")
    val statusId: Long? = null,

    @SerializedName("name")
    val name: String
)