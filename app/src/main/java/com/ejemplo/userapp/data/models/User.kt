package com.ejemplo.userapp.data.models

/**
 * Modelo de datos para representar un USUARIO
 * 
 * En MVVM, este es un modelo de DATOS (capa Data/Domain)
 * Representa la información completa de un usuario
 * 
 * @param id Identificador único del usuario (Long)
 * @param name Nombre del usuario
 * @param lastName Apellido del usuario
 * @param email Email del usuario (usado para login)
 * @param phone Teléfono del usuario
 * @param image URL de la imagen de perfil del usuario (nullable porque puede no tener imagen)
 * @param roles Lista de roles asignados al usuario
 */
data class User(
    val id: Long,                      // ID único del usuario
    val name: String,                  // Nombre
    val lastName: String,              // Apellido
    val email: String,                 // Email (usado para login)
    val phone: String,                 // Teléfono
    val image: String? = null,         // URL de imagen (puede ser null)
    val roles: List<Role> = emptyList() // Lista de roles del usuario
)
