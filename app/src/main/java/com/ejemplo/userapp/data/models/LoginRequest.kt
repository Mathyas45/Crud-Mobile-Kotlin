package com.ejemplo.userapp.data.models

/**
 * Modelo de REQUEST para el LOGIN
 * 
 * Este objeto se envía al endpoint POST /users/login
 * Contiene las credenciales del usuario
 * 
 * @param email Email del usuario
 * @param password Contraseña del usuario
 */
data class LoginRequest(
    val email: String,       // Email para autenticación
    val password: String     // Contraseña del usuario
)
