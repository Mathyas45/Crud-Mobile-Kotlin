package com.ejemplo.userapp.data.repository

import com.ejemplo.userapp.data.api.UserApiService
import com.ejemplo.userapp.data.models.CreateUserRequest
import com.ejemplo.userapp.data.models.LoginRequest
import com.ejemplo.userapp.data.models.LoginResponse
import com.ejemplo.userapp.data.models.User
import com.ejemplo.userapp.domain.repository.UserRepository
import okhttp3.MultipartBody
import okhttp3.RequestBody

/**
 * IMPLEMENTACIÓN del Repository (capa Data)
 * 
 * Esta clase implementa la interface UserRepository
 * Aquí es donde REALMENTE se hacen las peticiones a la API
 * 
 * En MVVM:
 * - El ViewModel llama al Repository
 * - El Repository llama a la API
 * - El Repository procesa la respuesta y la devuelve al ViewModel
 * 
 * @param apiService Servicio de la API (inyectado por constructor)
 */
class UserRepositoryImpl(
    private val apiService: UserApiService  // ← Recibe la API
) : UserRepository {

    /**
     * Implementación de LOGIN
     * 
     * Hace la petición POST /users/login
     * Maneja la respuesta y posibles errores
     */
    override suspend fun login(loginRequest: LoginRequest): LoginResponse? {
        return try {
            // Llamar a la API (esto es una llamada asíncrona gracias a "suspend")
            val response = apiService.login(loginRequest)
            
            // Verificar si la respuesta fue exitosa (código HTTP 2xx)
            if (response.isSuccessful) {
                // Devolver el body (LoginResponse)
                response.body()
            } else {
                // Si el código no es 2xx, devolver null
                // Aquí podrías lanzar una excepción personalizada con el error
                null
            }
        } catch (e: Exception) {
            // Si hay cualquier error (red, timeout, JSON inválido, etc.)
            // Imprimir el error en el log
            e.printStackTrace()
            // Devolver null
            null
        }
    }

    /**
     * Implementación de REGISTRO
     * 
     * Hace la petición POST /users/create
     * Similar a login, devuelve LoginResponse (token + usuario)
     */
    override suspend fun register(createUserRequest: CreateUserRequest): LoginResponse? {
        return try {
            // Llamar a la API
            val response = apiService.register(createUserRequest)
            
            // Verificar si fue exitoso
            if (response.isSuccessful) {
                // Devolver los datos
                response.body()
            } else {
                // Error HTTP
                null
            }
        } catch (e: Exception) {
            // Error de red u otro
            e.printStackTrace()
            null
        }
    }

    /**
     * Implementación de OBTENER PERFIL
     * 
     * Hace la petición GET /users/{id}
     * Requiere token de autenticación
     */
    override suspend fun getProfile(userId: Long, token: String): User? {
        return try {
            // Llamar a la API con el ID del usuario y el token
            val response = apiService.getProfile(userId, token)
            
            // Verificar si fue exitoso
            if (response.isSuccessful) {
                // Devolver el usuario
                response.body()
            } else {
                // Error HTTP (401 = no autenticado, 404 = usuario no encontrado, etc.)
                null
            }
        } catch (e: Exception) {
            // Error de red
            e.printStackTrace()
            null
        }
    }

    /**
     * Implementación de ACTUALIZAR PERFIL
     * 
     * Hace la petición PUT /users/{id}
     * Envía datos en formato multipart (permite archivos)
     */
    override suspend fun updateProfile(
        userId: Long,
        token: String,
        name: RequestBody,
        lastName: RequestBody,
        phone: RequestBody,
        image: MultipartBody.Part?
    ): User? {
        return try {
            // Llamar a la API
            val response = apiService.updateProfile(
                userId = userId,
                token = token,
                name = name,
                lastName = lastName,
                phone = phone,
                image = image
            )
            
            // Verificar si fue exitoso
            if (response.isSuccessful) {
                // Devolver el usuario actualizado
                response.body()
            } else {
                // Error HTTP
                null
            }
        } catch (e: Exception) {
            // Error de red
            e.printStackTrace()
            null
        }
    }
}

/**
 * PATRÓN REPOSITORY - ¿Por qué usarlo?
 * 
 * 1. SEPARACIÓN DE RESPONSABILIDADES:
 *    - ViewModel: Maneja la lógica de UI
 *    - Repository: Maneja el acceso a datos
 *    - API: Define los endpoints
 * 
 * 2. ABSTRACCIÓN:
 *    - El ViewModel no sabe de dónde vienen los datos
 *    - Podrías cambiar de API a base de datos local sin tocar el ViewModel
 * 
 * 3. TESTEABLE:
 *    - Puedes crear un FakeRepository para tests
 *    - No necesitas un servidor real para probar el ViewModel
 * 
 * 4. REUSABLE:
 *    - Varios ViewModels pueden usar el mismo Repository
 *    - No duplicas código de acceso a datos
 * 
 * FLUJO DE DATOS:
 * View (Activity) → ViewModel → Repository → API → Servidor
 *                   ↑           ↑            ↑
 *                   Observa     Procesa      Convierte
 *                   LiveData    Result       JSON
 */
