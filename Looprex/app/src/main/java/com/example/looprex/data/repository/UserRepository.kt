package com.example.looprex.data.repository

import com.example.looprex.data.remote.RemoteModule
import com.example.looprex.data.remote.api.*
import com.example.looprex.data.remote.dto.RoleDto
import com.example.looprex.data.remote.dto.UserDto

/**
 * Repositorio que se comunica con la API Users.
 */
class UserRepository(
    private val api: UsersApi = RemoteModule.createUsersService(UsersApi::class.java)
) {

    // 1. Login
    suspend fun login(email: String, password: String): Result<UserDto> = try {
        val response = api.login(LoginRequest(email, password))
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 2. Register
    suspend fun register(
        rut: String,
        name: String,
        lastname: String,
        email: String,
        phone: String,
        password: String,
        roleId: Int = 2,
        statusId: Long = 1
    ): Result<Long> = try {
        val newUser = UserDto(
            userId = null,
            rut = rut,
            name = name,
            lastname = lastname,
            email = email,
            phone = phone,
            password = password,
            profilePhoto = null,
            role = RoleDto(
                roleId = roleId,
                name = if (roleId == 1) "ADMIN" else "USER"
            ),
            statusId = statusId
        )

        val response = api.register(newUser)
        if (response.success && response.data != null) {
            Result.success(response.data.userId?: 0)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 3. Get by ID
    suspend fun getUserById(id: Long): Result<UserDto> = try {
        val response = api.getUserById(id)
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 4. Get all users
    suspend fun getAllUsers(): Result<List<UserDto>> = try {
        val response = api.getAllUsers()
        if (response.success && response.data != null) {
            Result.success(response.data)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 5. Update personal data
    suspend fun updateUserPersonalData(
        userId: Long,
        rut: String,
        name: String,
        lastname: String,
        phone: String
    ): Result<Unit> = try {
        val request = PersonalDataRequest(rut, name, lastname, phone)
        val response = api.updatePersonalData(userId, request)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 6. Update profile photo
    suspend fun updateProfilePhoto(userId: Long, photoUri: String): Result<Unit> = try {
        val request = ProfilePhotoRequest(photoUri)
        val response = api.updateProfilePhoto(userId, request)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 7. Update email
    suspend fun updateUserEmail(
        userId: Long,
        newEmail: String,
        currentPassword: String
    ): Result<Unit> = try {
        val request = EmailUpdateRequest(newEmail, currentPassword)
        val response = api.updateEmail(userId, request)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // 8. Update password
    suspend fun updateUserPassword(
        userId: Long,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> = try {
        val request = PasswordUpdateRequest(currentPassword, newPassword)
        val response = api.updatePassword(userId, request)
        if (response.success) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(response.message))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}