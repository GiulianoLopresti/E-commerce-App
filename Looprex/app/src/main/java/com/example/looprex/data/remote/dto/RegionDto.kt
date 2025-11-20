package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegionDto(
    @SerializedName("regionId")
    val regionId: Long? = null,

    @SerializedName("name")
    val name: String
)