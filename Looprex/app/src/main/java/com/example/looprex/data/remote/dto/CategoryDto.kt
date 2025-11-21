package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    @SerializedName("categoryId")
    val categoryId: Long? = null,

    @SerializedName("name")
    val name: String
)