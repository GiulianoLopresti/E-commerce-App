package com.example.looprex.repository

import com.example.looprex.data.repository.UserRepository
import com.example.looprex.repository.fakes.FakeUsersApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests para UserRepository.
 * Prueba la lógica del repositorio usando FakeUsersApi.
 */
class UserRepositoryTest {

    private lateinit var fakeApi: FakeUsersApi
    private lateinit var repository: UserRepository

    @Before
    fun setup() {
        fakeApi = FakeUsersApi()
        repository = UserRepository(fakeApi)
    }

    // ========== TESTS DE LOGIN ==========

    @Test
    fun login_conCredencialesValidas_retornaSuccess() = runTest {
        // Given: credenciales correctas de usuario pre-cargado
        val email = "admin@looprex.cl"
        val password = "Admin123!"

        // When: intentamos login
        val result = repository.login(email, password)

        // Then: debe ser exitoso y retornar el usuario
        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertNotNull(user)
        assertEquals(email, user?.email)
        assertEquals("Admin", user?.name)
        assertNull(user?.password) // No debe retornar password
    }

    @Test
    fun login_conPasswordIncorrecto_retornaFailure() = runTest {
        // Given: email correcto pero password incorrecto
        val email = "admin@looprex.cl"
        val password = "WrongPassword123!"

        // When: intentamos login
        val result = repository.login(email, password)

        // Then: debe fallar
        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertNotNull(exception)
        assertEquals("Credenciales inválidas", exception?.message)
    }

    @Test
    fun login_conEmailNoExistente_retornaFailure() = runTest {
        // Given: email que no existe
        val email = "noexiste@looprex.cl"
        val password = "Password123!"

        // When: intentamos login
        val result = repository.login(email, password)

        // Then: debe fallar
        assertTrue(result.isFailure)
    }

    @Test
    fun login_cuandoApiRetornaError_retornaFailure() = runTest {
        // Given: API configurada para retornar error
        fakeApi.shouldReturnError = true
        fakeApi.errorMessage = "Error de servidor"

        // When: intentamos login
        val result = repository.login("admin@looprex.cl", "Admin123!")

        // Then: debe fallar con el mensaje del error
        assertTrue(result.isFailure)
        assertEquals("Error de servidor", result.exceptionOrNull()?.message)
    }

    // ========== TESTS DE REGISTER ==========

    @Test
    fun register_conDatosValidos_retornaSuccessConUserId() = runTest {
        // Given: datos de nuevo usuario
        val rut = "33333333-3"
        val name = "Nuevo"
        val lastname = "Usuario"
        val email = "nuevo@looprex.cl"
        val phone = "933333333"
        val password = "Nuevo123!"

        // When: registramos usuario
        val result = repository.register(rut, name, lastname, email, phone, password)

        // Then: debe ser exitoso y retornar un ID válido
        assertTrue(result.isSuccess)
        val userId = result.getOrNull()
        assertNotNull(userId)
        assertTrue(userId!! > 0)
    }

    @Test
    fun register_conEmailDuplicado_retornaFailure() = runTest {
        // Given: email que ya existe
        val email = "admin@looprex.cl" // Ya existe en FakeUsersApi

        // When: intentamos registrar con ese email
        val result = repository.register(
            rut = "44444444-4",
            name = "Test",
            lastname = "User",
            email = email,
            phone = "944444444",
            password = "Test123!"
        )

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("El email ya está registrado", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_conRutDuplicado_retornaFailure() = runTest {
        // Given: RUT que ya existe
        val rut = "11111111-1" // Ya existe en FakeUsersApi

        // When: intentamos registrar con ese RUT
        val result = repository.register(
            rut = rut,
            name = "Test",
            lastname = "User",
            email = "nuevo@looprex.cl",
            phone = "944444444",
            password = "Test123!"
        )

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("El RUT ya está registrado", result.exceptionOrNull()?.message)
    }

    // ========== TESTS DE GET BY ID ==========

    @Test
    fun getUserById_conIdExistente_retornaSuccess() = runTest {
        // Given: ID de usuario existente
        val userId = 1L // Admin user

        // When: obtenemos usuario por ID
        val result = repository.getUserById(userId)

        // Then: debe retornar el usuario correcto
        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertNotNull(user)
        assertEquals(userId, user?.userId)
        assertEquals("admin@looprex.cl", user?.email)
    }

    @Test
    fun getUserById_conIdNoExistente_retornaFailure() = runTest {
        // Given: ID que no existe
        val userId = 999L

        // When: intentamos obtener usuario
        val result = repository.getUserById(userId)

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("Usuario no encontrado", result.exceptionOrNull()?.message)
    }

    // ========== TESTS DE GET ALL USERS ==========

    @Test
    fun getAllUsers_retornaTodosLosUsuarios() = runTest {
        // Given: FakeUsersApi con 2 usuarios pre-cargados

        // When: obtenemos todos los usuarios
        val result = repository.getAllUsers()

        // Then: debe retornar la lista correcta
        assertTrue(result.isSuccess)
        val users = result.getOrNull()
        assertNotNull(users)
        assertEquals(2, users?.size)

        // Verificar que no retorna passwords
        assertTrue(users?.all { it.password == null } == true)
    }

    @Test
    fun getAllUsers_despuesDeRegistrarNuevo_retornaListaActualizada() = runTest {
        // Given: registramos un nuevo usuario
        repository.register(
            rut = "33333333-3",
            name = "Nuevo",
            lastname = "Usuario",
            email = "nuevo@looprex.cl",
            phone = "933333333",
            password = "Nuevo123!"
        )

        // When: obtenemos todos los usuarios
        val result = repository.getAllUsers()

        // Then: debe incluir el nuevo usuario
        assertTrue(result.isSuccess)
        val users = result.getOrNull()
        assertEquals(3, users?.size)
    }

    // ========== TESTS DE UPDATE PERSONAL DATA ==========

    @Test
    fun updateUserPersonalData_conDatosValidos_retornaSuccess() = runTest {
        // Given: usuario existente y nuevos datos
        val userId = 1L
        val newRut = "12345678-5"
        val newName = "Admin Actualizado"
        val newLastname = "Test Actualizado"
        val newPhone = "999999999"

        // When: actualizamos datos personales
        val result = repository.updateUserPersonalData(
            userId = userId,
            rut = newRut,
            name = newName,
            lastname = newLastname,
            phone = newPhone
        )

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)

        // Verificar que se actualizó
        val userResult = repository.getUserById(userId)
        val updatedUser = userResult.getOrNull()
        assertEquals(newName, updatedUser?.name)
        assertEquals(newPhone, updatedUser?.phone)
    }

    @Test
    fun updateUserPersonalData_conIdNoExistente_retornaFailure() = runTest {
        // Given: ID que no existe
        val userId = 999L

        // When: intentamos actualizar
        val result = repository.updateUserPersonalData(
            userId = userId,
            rut = "12345678-5",
            name = "Test",
            lastname = "Test",
            phone = "999999999"
        )

        // Then: debe fallar
        assertTrue(result.isFailure)
    }

    // ========== TESTS DE UPDATE PASSWORD ==========

    @Test
    fun updateUserPassword_conPasswordActualCorrecta_retornaSuccess() = runTest {
        // Given: usuario y contraseñas
        val userId = 1L
        val currentPassword = "Admin123!"
        val newPassword = "NewAdmin123!"

        // When: actualizamos password
        val result = repository.updateUserPassword(userId, currentPassword, newPassword)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)

        // Verificar que se actualizó (intentar login con nueva password)
        val loginResult = repository.login("admin@looprex.cl", newPassword)
        assertTrue(loginResult.isSuccess)
    }

    @Test
    fun updateUserPassword_conPasswordActualIncorrecta_retornaFailure() = runTest {
        // Given: password actual incorrecta
        val userId = 1L
        val wrongCurrentPassword = "WrongPassword123!"
        val newPassword = "NewAdmin123!"

        // When: intentamos actualizar
        val result = repository.updateUserPassword(userId, wrongCurrentPassword, newPassword)

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("Contraseña actual incorrecta", result.exceptionOrNull()?.message)
    }

    // ========== TESTS DE UPDATE EMAIL ==========

    @Test
    fun updateUserEmail_conDatosValidos_retornaSuccess() = runTest {
        // Given: usuario y nuevo email
        val userId = 1L
        val newEmail = "newadmin@looprex.cl"
        val password = "Admin123!"

        // When: actualizamos email
        val result = repository.updateUserEmail(userId, newEmail, password)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)

        // Verificar que se actualizó
        val userResult = repository.getUserById(userId)
        assertEquals(newEmail, userResult.getOrNull()?.email)
    }

    @Test
    fun updateUserEmail_conEmailDuplicado_retornaFailure() = runTest {
        // Given: email que ya está en uso por otro usuario
        val userId = 1L
        val duplicateEmail = "user@looprex.cl" // Email del user con ID 2
        val password = "Admin123!"

        // When: intentamos actualizar
        val result = repository.updateUserEmail(userId, duplicateEmail, password)

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("El email ya está en uso", result.exceptionOrNull()?.message)
    }

    @Test
    fun updateUserEmail_conPasswordIncorrecta_retornaFailure() = runTest {
        // Given: password incorrecta
        val userId = 1L
        val newEmail = "newadmin@looprex.cl"
        val wrongPassword = "WrongPassword123!"

        // When: intentamos actualizar
        val result = repository.updateUserEmail(userId, newEmail, wrongPassword)

        // Then: debe fallar
        assertTrue(result.isFailure)
        assertEquals("Contraseña incorrecta", result.exceptionOrNull()?.message)
    }

    // ========== TESTS DE UPDATE PROFILE PHOTO ==========

    @Test
    fun updateProfilePhoto_conDatosValidos_retornaSuccess() = runTest {
        // Given: usuario y URI de foto
        val userId = 1L
        val photoUri = "content://media/external/images/1"

        // When: actualizamos foto
        val result = repository.updateProfilePhoto(userId, photoUri)

        // Then: debe ser exitoso
        assertTrue(result.isSuccess)

        // Verificar que se actualizó
        val userResult = repository.getUserById(userId)
        assertEquals(photoUri, userResult.getOrNull()?.profilePhoto)
    }

    @Test
    fun updateProfilePhoto_conIdNoExistente_retornaFailure() = runTest {
        // Given: ID que no existe
        val userId = 999L
        val photoUri = "content://media/external/images/1"

        // When: intentamos actualizar
        val result = repository.updateProfilePhoto(userId, photoUri)

        // Then: debe fallar
        assertTrue(result.isFailure)
    }
}