// data/remote/dto/UserDto.kt
package com.example.looprex.data.remote.dto

data class UserDto(
    val id: Long = 0,
    val rut: String,
    val name: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val roleId: Int,
    val statusId: Long
    // NO incluyas password aquí (no se devuelve del backend)
)

// data/remote/dto/RoleDto.kt
data class RoleDto(
    val id: Int,
    val nombre: String
)

// data/remote/dto/LoginRequest.kt
data class LoginRequest(
    val email: String,
    val password: String
)

// data/remote/dto/LoginResponse.kt
data class LoginResponse(
    val token: String,
    val user: UserDto
)

// data/remote/dto/RegisterRequest.kt
data class RegisterRequest(
    val rut: String,
    val name: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val password: String,
    val roleId: Int = 2 // Cliente por defecto
)