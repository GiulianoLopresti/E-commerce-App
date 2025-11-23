package com.example.looprex.repository.fakes

import com.example.looprex.data.remote.api.ApiResponse
import com.example.looprex.data.remote.api.EmailUpdateRequest
import com.example.looprex.data.remote.api.LoginRequest
import com.example.looprex.data.remote.api.PasswordUpdateRequest
import com.example.looprex.data.remote.api.PersonalDataRequest
import com.example.looprex.data.remote.api.ProfilePhotoRequest
import com.example.looprex.data.remote.api.UsersApi
import com.example.looprex.data.remote.dto.RoleDto
import com.example.looprex.data.remote.dto.UserDto

/**
 * Fake implementation de UsersApi para testing.
 * Simula el comportamiento del backend sin hacer llamadas HTTP reales.
 */
class FakeUsersApi : UsersApi {

    // ========== DATOS EN MEMORIA (simula la BD del backend) ==========
    private val users = mutableListOf<UserDto>()
    private var nextId = 1L

    // ========== FLAGS PARA SIMULAR ERRORES EN TESTS ==========
    var shouldReturnError = false
    var errorMessage = "Error simulado"
    var errorCode = 500

    init {
        // Usuarios de prueba pre-cargados
        users.add(
            UserDto(
                userId = nextId++,
                rut = "11111111-1",
                name = "Admin",
                lastname = "Test",
                email = "admin@looprex.cl",
                phone = "911111111",
                password = "Admin123!",
                profilePhoto = null,
                role = RoleDto(roleId = 1, name = "ADMIN"),
                statusId = 1
            )
        )
        users.add(
            UserDto(
                userId = nextId++,
                rut = "22222222-2",
                name = "User",
                lastname = "Test",
                email = "user@looprex.cl",
                phone = "922222222",
                password = "User123!",
                profilePhoto = null,
                role = RoleDto(roleId = 2, name = "USER"),
                statusId = 1
            )
        )
    }

    // ========== IMPLEMENTACIÓN DE UsersApi ==========

    override suspend fun login(credentials: LoginRequest): ApiResponse<UserDto> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val user = users.find { it.email == credentials.email && it.password == credentials.password }

        return if (user != null) {
            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Login exitoso",
                data = user.copy(password = null) // No retornar password
            )
        } else {
            ApiResponse(
                success = false,
                statusCode = 401,
                message = "Credenciales inválidas",
                data = null
            )
        }
    }

    override suspend fun register(user: UserDto): ApiResponse<UserDto> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        // Validar email duplicado
        if (users.any { it.email == user.email }) {
            return ApiResponse(
                success = false,
                statusCode = 400,
                message = "El email ya está registrado",
                data = null
            )
        }

        // Validar RUT duplicado
        if (users.any { it.rut == user.rut }) {
            return ApiResponse(
                success = false,
                statusCode = 400,
                message = "El RUT ya está registrado",
                data = null
            )
        }

        val newUser = user.copy(userId = nextId++)
        users.add(newUser)

        return ApiResponse(
            success = true,
            statusCode = 201,
            message = "Usuario registrado exitosamente",
            data = newUser.copy(password = null)
        )
    }

    override suspend fun getUserById(id: Long): ApiResponse<UserDto> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val user = users.find { it.userId == id }

        return if (user != null) {
            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Usuario encontrado",
                data = user.copy(password = null)
            )
        } else {
            ApiResponse(
                success = false,
                statusCode = 404,
                message = "Usuario no encontrado",
                data = null
            )
        }
    }

    override suspend fun getAllUsers(): ApiResponse<List<UserDto>> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val usersWithoutPassword = users.map { it.copy(password = null) }

        return ApiResponse(
            success = true,
            statusCode = 200,
            message = "Usuarios obtenidos",
            data = usersWithoutPassword,
            count = usersWithoutPassword.size
        )
    }

    override suspend fun updatePersonalData(
        id: Long,
        data: PersonalDataRequest
    ): ApiResponse<UserDto> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val index = users.indexOfFirst { it.userId == id }

        return if (index != -1) {
            val updatedUser = users[index].copy(
                rut = data.rut,
                name = data.name,
                lastname = data.lastname,
                phone = data.phone
            )
            users[index] = updatedUser

            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Datos personales actualizados",
                data = updatedUser.copy(password = null)
            )
        } else {
            ApiResponse(
                success = false,
                statusCode = 404,
                message = "Usuario no encontrado",
                data = null
            )
        }
    }

    override suspend fun updateProfilePhoto(
        id: Long,
        data: ProfilePhotoRequest
    ): ApiResponse<UserDto> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val index = users.indexOfFirst { it.userId == id }

        return if (index != -1) {
            val updatedUser = users[index].copy(profilePhoto = data.photoUri)
            users[index] = updatedUser

            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Foto de perfil actualizada",
                data = updatedUser.copy(password = null)
            )
        } else {
            ApiResponse(
                success = false,
                statusCode = 404,
                message = "Usuario no encontrado",
                data = null
            )
        }
    }

    override suspend fun updatePassword(
        id: Long,
        data: PasswordUpdateRequest
    ): ApiResponse<String> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val user = users.find { it.userId == id }

        return if (user == null) {
            ApiResponse(
                success = false,
                statusCode = 404,
                message = "Usuario no encontrado",
                data = null
            )
        } else if (user.password != data.currentPassword) {
            ApiResponse(
                success = false,
                statusCode = 400,
                message = "Contraseña actual incorrecta",
                data = null
            )
        } else {
            val index = users.indexOfFirst { it.userId == id }
            users[index] = user.copy(password = data.newPassword)

            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Contraseña actualizada exitosamente",
                data = "Contraseña actualizada"
            )
        }
    }

    override suspend fun updateEmail(
        id: Long,
        data: EmailUpdateRequest
    ): ApiResponse<UserDto> {
        if (shouldReturnError) {
            return ApiResponse(
                success = false,
                statusCode = errorCode,
                message = errorMessage,
                data = null
            )
        }

        val user = users.find { it.userId == id }

        return if (user == null) {
            ApiResponse(
                success = false,
                statusCode = 404,
                message = "Usuario no encontrado",
                data = null
            )
        } else if (user.password != data.confirmPassword) {
            ApiResponse(
                success = false,
                statusCode = 400,
                message = "Contraseña incorrecta",
                data = null
            )
        } else if (users.any { it.email == data.newEmail && it.userId != id }) {
            ApiResponse(
                success = false,
                statusCode = 400,
                message = "El email ya está en uso",
                data = null
            )
        } else {
            val index = users.indexOfFirst { it.userId == id }
            val updatedUser = users[index].copy(email = data.newEmail)
            users[index] = updatedUser

            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Email actualizado exitosamente",
                data = updatedUser.copy(password = null)
            )
        }
    }

    // ========== MÉTODOS HELPER PARA TESTS ==========

    /**
     * Reinicia el estado del fake a valores iniciales
     */
    fun reset() {
        users.clear()
        nextId = 1L
        shouldReturnError = false
        errorCode = 500
        errorMessage = "Error simulado"
    }

    /**
     * Obtiene la cantidad de usuarios
     */
    fun getUserCount(): Int = users.size

    /**
     * Agrega un usuario manualmente (útil para tests)
     */
    fun addUser(user: UserDto) {
        users.add(user)
    }

    /**
     * Obtiene todos los usuarios (para verificaciones en tests)
     */
    fun getAllUsersInternal(): List<UserDto> = users.toList()
}