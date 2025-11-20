package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ComunaDto(
    @SerializedName("comunaId")
    val comunaId: Long? = null,

    @SerializedName("name")
    val name: String,

    @SerializedName("region")
    val region: RegionDto
)