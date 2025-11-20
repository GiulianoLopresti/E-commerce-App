package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RoleDto(
    @SerializedName("roleId")
    val roleId: Int,

    @SerializedName("name")
    val name: String
)