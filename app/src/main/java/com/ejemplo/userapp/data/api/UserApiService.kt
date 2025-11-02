package com.ejemplo.userapp.data.api

import com.ejemplo.userapp.data.models.CreateUserRequest
import com.ejemplo.userapp.data.models.LoginRequest
import com.ejemplo.userapp.data.models.LoginResponse
import com.ejemplo.userapp.data.models.User
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * INTERFACE de la API - Define todos los endpoints del backend
 * 
 * En MVVM, esto pertenece a la capa DATA
 * Retrofit usa esta interface para generar automáticamente el código que hace las peticiones HTTP
 * 
 * Cada función representa un endpoint de la API
 * Las anotaciones (@POST, @GET, etc.) le dicen a Retrofit cómo hacer la petición
 */
interface UserApiService {
    // Solo DEFINE las peticiones, NO las implementa
    /**
     * LOGIN de usuario
     * 
     * Endpoint: POST /users/login
     * Body: LoginRequest (email y password en formato JSON)
     * Response: LoginResponse (token + datos del usuario)
     * 
     * @param loginRequest Credenciales del usuario
     * @return Response con LoginResponse si es exitoso
     */
    @POST("auth/login")
    suspend fun login(
        @Body loginRequest: LoginRequest  // @Body = envía el objeto como JSON en el cuerpo
    ): Response<LoginResponse>            // Response<T> permite manejar errores HTTP
    // "suspend" = esta función es una coroutine (se ejecuta de forma asíncrona)

    /**
     * REGISTRO de nuevo usuario
     * 
     * Endpoint: POST /users/create
     * Body: CreateUserRequest (nombre, apellido, email, teléfono, password)
     * Response: LoginResponse (igual que login, devuelve token + usuario)
     * 
     * @param createUserRequest Datos del nuevo usuario
     * @return Response con LoginResponse si es exitoso
     */
    @POST("users/create")
    suspend fun register(
        @Body createUserRequest: CreateUserRequest
    ): Response<LoginResponse>

    /**
     * OBTENER perfil de usuario
     * 
     * Endpoint: GET /users/{id}
     * Headers: Authorization: Bearer {token}
     * Response: User (información del usuario)
     * 
     * Este endpoint está PROTEGIDO - requiere autenticación
     * El token se agrega automáticamente por el AuthInterceptor
     * 
     * @param userId ID del usuario a consultar
     * @param token Token de autenticación (formato "Bearer xxx")
     * @return Response con User si es exitoso
     */
    @GET("users/{id}")
    suspend fun getProfile(
        @Path("id") userId: Long,          // @Path = reemplaza {id} en la URL
        @Header("Authorization") token: String  // @Header = agrega header HTTP
    ): Response<User>

    /**
     * ACTUALIZAR perfil de usuario
     * 
     * Endpoint: PUT /users/{id}
     * Content-Type: multipart/form-data (permite enviar archivos)
     * Headers: Authorization: Bearer {token}
     * Body: name, lastName, phone (como campos), file (imagen)
     * Response: User (usuario actualizado)
     * 
     * Este endpoint usa multipart porque puede incluir una imagen
     * 
     * @param userId ID del usuario a actualizar
     * @param token Token de autenticación
     * @param name Nuevo nombre (como parte del formulario)
     * @param lastName Nuevo apellido
     * @param phone Nuevo teléfono
     * @param image Archivo de imagen (nullable - opcional)
     * @return Response con User actualizado
     */
    @Multipart  // Indica que el contenido es multipart/form-data
    @PUT("users/{id}")
    suspend fun updateProfile(
        @Path("id") userId: Long,
        @Header("Authorization") token: String,
        @Part("name") name: RequestBody,        // @Part = campo del formulario multipart
        @Part("lastName") lastName: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part image: MultipartBody.Part?        // @Part sin nombre = archivo
    ): Response<User>
}

/**
 * NOTAS IMPORTANTES:
 * 
 * 1. "suspend" hace que la función sea una coroutine
 *    - Permite ejecutar operaciones de red sin bloquear el hilo principal
 *    - Debe llamarse desde otra coroutine o desde un ViewModel con viewModelScope
 * 
 * 2. Response<T> en lugar de T directamente
 *    - Permite acceder al código HTTP (200, 404, 500, etc.)
 *    - Permite manejar errores personalizados
 *    - response.isSuccessful indica si fue exitoso (código 2xx)
 *    - response.body() obtiene el objeto T
 *    - response.errorBody() obtiene el mensaje de error
 * 
 * 3. @Body vs @Part vs @Path vs @Header vs @Query
 *    - @Body: Envía un objeto completo como JSON
 *    - @Part: Campo de un formulario multipart (para archivos)
 *    - @Path: Reemplaza {variable} en la URL
 *    - @Header: Agrega un header HTTP
 *    - @Query: Agrega parámetros en la URL (?param=value)
 */
