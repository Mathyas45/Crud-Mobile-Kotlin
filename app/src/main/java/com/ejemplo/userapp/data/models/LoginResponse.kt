package com.ejemplo.userapp.data.models

/**
 * Modelo de RESPONSE para LOGIN y REGISTRO
 * 
 * Este objeto se recibe como respuesta de:
 * - POST /users/login
 * - POST /users/create
 * 
 * Contiene el token de autenticación y la información del usuario
 * 
 * @param token Token de autenticación (formato "Bearer xxx")
 * @param user Información completa del usuario autenticado
 */
data class LoginResponse(
    val token: String,    // Token de autenticación (ej: "Bearer eyJhbGciOiJIUzI1...")
    val user: User        // Datos del usuario
)
