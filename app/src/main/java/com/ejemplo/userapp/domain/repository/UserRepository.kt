package com.ejemplo.userapp.domain.repository

import com.ejemplo.userapp.data.models.CreateUserRequest
import com.ejemplo.userapp.data.models.LoginRequest
import com.ejemplo.userapp.data.models.LoginResponse
import com.ejemplo.userapp.data.models.User
import okhttp3.MultipartBody
import okhttp3.RequestBody

/**
 * INTERFACE del REPOSITORY (capa Domain)
 * 
 * En MVVM con Clean Architecture:
 * - Domain = reglas de negocio, independiente de frameworks
 * - Esta interface define QUÉ operaciones puede hacer la app
 * - NO dice CÓMO se hacen (eso lo hace la implementación)
 * 
 * Ventajas:
 * - Abstracción: el ViewModel no sabe si los datos vienen de la API, base de datos, etc.
 * - Testeable: puedes crear un FakeRepository para tests
 * - Flexible: puedes cambiar la implementación sin tocar el ViewModel
 */
interface UserRepository {

    /**
     * Iniciar sesión
     * 
     * @param loginRequest Credenciales del usuario
     * @return LoginResponse con token y datos del usuario, o null si falla
     */
    suspend fun login(loginRequest: LoginRequest): LoginResponse?

    /**
     * Registrar nuevo usuario
     * 
     * @param createUserRequest Datos del nuevo usuario
     * @return LoginResponse con token y datos del usuario, o null si falla
     */
    suspend fun register(createUserRequest: CreateUserRequest): LoginResponse?

    /**
     * Obtener perfil de usuario
     * 
     * @param userId ID del usuario
     * @param token Token de autenticación
     * @return User con los datos del perfil, o null si falla
     */
    suspend fun getProfile(userId: Long, token: String): User?

    /**
     * Actualizar perfil de usuario
     * 
     * @param userId ID del usuario
     * @param token Token de autenticación
     * @param name Nuevo nombre
     * @param lastName Nuevo apellido
     * @param phone Nuevo teléfono
     * @param image Imagen de perfil (opcional)
     * @return User actualizado, o null si falla
     */
    suspend fun updateProfile(
        userId: Long,
        token: String,
        name: RequestBody,
        lastName: RequestBody,
        phone: RequestBody,
        image: MultipartBody.Part?
    ): User?
}
