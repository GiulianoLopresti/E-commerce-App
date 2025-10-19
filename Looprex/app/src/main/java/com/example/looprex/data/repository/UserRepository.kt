package com.example.looprex.data.repository

import com.example.looprex.data.local.model.user.UserDao
import com.example.looprex.data.local.model.user.UserEntity

class UserRepository(
    private val userDao: UserDao
) {

    // Login
    suspend fun login(email: String, password: String): Result<UserEntity> {
        val user = userDao.getByEmail(email)
        return if (user != null && user.password == password) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Credenciales inválidas"))
        }
    }

    // Registro
    suspend fun register(
        name: String,
        lastName: String,
        email: String,
        phone: String,
        password: String
    ): Result<Long> {
        val exists = userDao.getByEmail(email) != null
        if (exists) {
            return Result.failure(IllegalStateException("El correo ya está registrado"))
        }

        val id = userDao.insert(
            UserEntity(
                rut = "",
                name = name,
                lastName = lastName,
                email = email,
                phone = phone,
                password = password,
                idRole = 2,
                idState = 1
            )
        )
        return Result.success(id)
    }
}