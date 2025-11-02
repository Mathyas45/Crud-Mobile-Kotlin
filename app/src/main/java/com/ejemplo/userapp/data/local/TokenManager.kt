package com.ejemplo.userapp.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * CLASE para manejar el TOKEN de autenticación usando SharedPreferences
 * 
 * SharedPreferences es un sistema de almacenamiento local clave-valor en Android
 * Perfecto para guardar datos simples como tokens, configuraciones, etc.
 * Los datos persisten incluso cuando cierras la app
 * 
 * En MVVM, esto pertenece a la capa DATA (fuente de datos local)
 * 
 * @param context Contexto de Android necesario para acceder a SharedPreferences
 */
class TokenManager(context: Context) {

    // Referencia a SharedPreferences
    // "private" = solo se puede usar dentro de esta clase
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREF_NAME,              // Nombre del archivo de preferencias
        Context.MODE_PRIVATE    // Modo privado (solo esta app puede acceder)
    )

    /**
     * GUARDAR el token de autenticación
     * 
     * Se llama después de login o registro exitoso
     * 
     * @param token Token en formato "Bearer xxx"
     */
    fun guardarToken(token: String) {
        // edit() abre el modo edición de SharedPreferences
        sharedPreferences.edit()
            // putString guarda un valor String con una clave
            .putString(KEY_TOKEN, token)
            // apply() guarda los cambios de forma asíncrona
            .apply()
    }

    /**
     * OBTENER el token guardado
     * 
     * Se llama antes de hacer peticiones a endpoints protegidos
     * 
     * @return Token guardado o null si no existe
     */
    fun obtenerToken(): String? {
        // getString obtiene el valor asociado a la clave
        // El segundo parámetro (null) es el valor por defecto si no existe
        return sharedPreferences.getString(KEY_TOKEN, null)
    }

    /**
     * VERIFICAR si hay un token guardado
     * 
     * Útil para saber si el usuario está autenticado
     * 
     * @return true si hay token, false si no
     */
    fun tieneToken(): Boolean {
        // Obtener el token y verificar si no es null ni vacío
        return !obtenerToken().isNullOrEmpty()
    }

    /**
     * ELIMINAR el token (logout)
     * 
     * Se llama cuando el usuario cierra sesión
     */
    fun eliminarToken() {
        sharedPreferences.edit()
            // remove() elimina la clave y su valor
            .remove(KEY_TOKEN)
            .apply()
    }

    /**
     * LIMPIAR todos los datos guardados
     * 
     * Útil para logout completo o resetear la app
     */
    fun limpiarTodo() {
        sharedPreferences.edit()
            // clear() elimina todo
            .clear()
            .apply()
    }

    // Companion object = similar a static en Java
    // Permite acceder a estas constantes sin crear una instancia de la clase
    companion object {
        // Nombre del archivo SharedPreferences
        private const val PREF_NAME = "user_app_prefs"
        
        // Clave para guardar el token
        private const val KEY_TOKEN = "auth_token"
    }
}

/**
 * EJEMPLO DE USO:
 * 
 * // En una Activity o ViewModel:
 * val tokenManager = TokenManager(context)
 * 
 * // Guardar token después del login
 * tokenManager.guardarToken("Bearer abc123xyz")
 * 
 * // Obtener token para hacer una petición
 * val token = tokenManager.obtenerToken()
 * if (token != null) {
 *     // Hacer petición con el token
 * }
 * 
 * // Verificar si está autenticado
 * if (tokenManager.tieneToken()) {
 *     // Usuario logueado
 * } else {
 *     // Ir a pantalla de login
 * }
 * 
 * // Logout
 * tokenManager.eliminarToken()
 */
