package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO que representa un usuario en el backend.
 */
data class UserDto(
    @SerializedName("userId")
    val userId: Long? = null,

    @SerializedName("rut")
    val rut: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("lastname")
    val lastname: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("password")
    val password: String? = null,

    @SerializedName("profilePhoto")
    val profilePhoto: String? = null,

    @SerializedName("role")
    val role: RoleDto = RoleDto(roleId = 2, name = "USER"),

    @SerializedName("statusId")
    val statusId: Long = 1
)