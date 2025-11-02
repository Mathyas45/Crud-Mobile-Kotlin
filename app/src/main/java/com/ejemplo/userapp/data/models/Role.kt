package com.ejemplo.userapp.data.models

/**
 * Modelo de datos para representar un ROL de usuario
 * 
 * En MVVM, este es un modelo de DATOS (capa Data/Domain)
 * Representa la estructura que viene de la API
 * 
 * @param id Identificador único del rol (String según la API)
 * @param name Nombre del rol (ej: "ADMIN", "CLIENTE")
 * @param image URL de la imagen del rol
 * @param route Ruta de navegación asociada al rol
 */
data class Role(
    val id: String,           // ID del rol
    val name: String,         // Nombre del rol
    val image: String,        // URL de la imagen del rol
    val route: String         // Ruta para navegar según el rol
)
