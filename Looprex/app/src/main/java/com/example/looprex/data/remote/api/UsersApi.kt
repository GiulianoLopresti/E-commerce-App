package com.example.looprex.data.remote.api

import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz de endpoints del microservicio Users (MS1)
 * Sigue el patrón de JsonPlaceholderApi del AppExample
 */
interface UsersApi {

    // 1. Login
    @POST("api/users/login")
    suspend fun login(@Body credentials: LoginRequest): ApiResponse<UserDto>

    // 2. Register
    @POST("api/users/register")
    suspend fun register(@Body user: UserDto): ApiResponse<UserDto>

    // 3. Get by ID
    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): ApiResponse<UserDto>

    // 4. Get all
    @GET("api/users")
    suspend fun getAllUsers(): ApiResponse<List<UserDto>>

    // 5. Update personal data
    @PUT("api/users/{id}/personal-data")
    suspend fun updatePersonalData(
        @Path("id") id: Long,
        @Body data: PersonalDataRequest
    ): ApiResponse<UserDto>

    // 6. Update photo
    @PUT("api/users/{id}/profile-photo")
    suspend fun updateProfilePhoto(
        @Path("id") id: Long,
        @Body data: ProfilePhotoRequest
    ): ApiResponse<UserDto>

    // 7. Update password
    @PUT("api/users/{id}/password")
    suspend fun updatePassword(
        @Path("id") id: Long,
        @Body data: PasswordUpdateRequest
    ): ApiResponse<String>

    // 8. Update email
    @PUT("api/users/{id}/email")
    suspend fun updateEmail(
        @Path("id") id: Long,
        @Body data: EmailUpdateRequest
    ): ApiResponse<UserDto>
}

// ========== REQUEST DTOs ==========

data class LoginRequest(
    val email: String,
    val password: String
)

data class PersonalDataRequest(
    val rut: String,
    val name: String,
    val lastname: String,
    val phone: String
)

data class ProfilePhotoRequest(
    val photoUri: String
)

data class PasswordUpdateRequest(
    val currentPassword: String,
    val newPassword: String
)

data class EmailUpdateRequest(
    val newEmail: String,
    val confirmPassword: String
)