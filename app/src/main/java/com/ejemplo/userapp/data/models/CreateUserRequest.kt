package com.ejemplo.userapp.data.models

/**
 * Modelo de REQUEST para CREAR USUARIO (Registro)
 * 
 * Este objeto se envía al endpoint POST /users/create
 * Contiene toda la información necesaria para crear un nuevo usuario
 * 
 * @param name Nombre del usuario
 * @param lastName Apellido del usuario
 * @param email Email del usuario (debe ser único)
 * @param phone Teléfono del usuario
 * @param password Contraseña del usuario
 */
data class CreateUserRequest(
    val name: String,        // Nombre
    val lastName: String,    // Apellido
    val email: String,       // Email (debe ser único en el sistema)
    val phone: String,       // Teléfono
    val password: String     // Contraseña
)
