package com.example.looprex.data.repository

import com.example.looprex.data.local.model.user.UserDao
import com.example.looprex.data.local.model.user.UserEntity

class UserRepository(
    private val userDao: UserDao
) {

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val user = userDao.getByEmail(email)
        return if (user != null && user.password == password) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Credenciales inválidas"))
        }
    }

    suspend fun register(
        rut: String,
        name: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        roleId: Int = 2,
        statusId: Long = 1
    ): Result<Long> {
        val exists = userDao.getByEmail(email) != null
        if (exists) {
            return Result.failure(IllegalStateException("El correo ya está registrado"))
        }

        val id = userDao.insert(
            UserEntity(
                rut = rut,
                name = name,
                lastName = lastName,
                email = email,
                phone = phone,
                password = password,
                roleId = roleId,
                statusId = statusId
            )
        )
        return Result.success(id)
    }

    suspend fun getUserById(id: Long): UserEntity? {
        return userDao.getById(id)
    }

    suspend fun updateUser(user: UserEntity): Result<Unit> {
        return try {
            userDao.update(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllUsers(): List<UserEntity> {
        return userDao.getAll()
    }

    suspend fun updateUserPersonalData(
        userId: Long,
        rut: String,
        name: String,
        lastName: String,
        phone: String
    ): Result<Unit> {
        return try {
            val user = userDao.getById(userId)
            if (user == null) {
                return Result.failure(IllegalArgumentException("Usuario no encontrado"))
            }
            val updatedUser = user.copy(
                rut = rut,
                name = name,
                lastName = lastName,
                phone = phone
            )
            userDao.update(updatedUser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfilePhoto(userId: Long, photoUri: String): Result<Unit> {
        return try {
            val user = userDao.getById(userId)
            if (user == null) {
                return Result.failure(IllegalArgumentException("Usuario no encontrado"))
            }
            val updatedUser = user.copy(profilePhoto = photoUri)
            userDao.update(updatedUser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserEmail(
        userId: Long,
        newEmail: String,
        currentPassword: String
    ): Result<Unit> {
        return try {
            val user = userDao.getById(userId)
            if (user == null) {
                return Result.failure(IllegalArgumentException("Usuario no encontrado"))
            }

            if (user.password != currentPassword) {
                return Result.failure(IllegalArgumentException("Contraseña actual incorrecta"))
            }

            val emailExists = userDao.getByEmail(newEmail)
            if (emailExists != null && emailExists.userId != userId) {
                return Result.failure(IllegalArgumentException("El correo ya está registrado"))
            }

            val updatedUser = user.copy(email = newEmail)
            userDao.update(updatedUser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserPassword(
        userId: Long,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            val user = userDao.getById(userId)
            if (user == null) {
                return Result.failure(IllegalArgumentException("Usuario no encontrado"))
            }

            if (user.password != currentPassword) {
                return Result.failure(IllegalArgumentException("Contraseña actual incorrecta"))
            }

            val updatedUser = user.copy(password = newPassword)
            userDao.update(updatedUser)
            Result.success(Unit)
            } catch (e: Exception) {
            Result.failure(e)
        }
    }
}