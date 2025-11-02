package com.ejemplo.userapp.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.User
import com.ejemplo.userapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * VIEWMODEL para la pantalla de PERFIL
 * 
 * Muestra la información del usuario autenticado
 * Carga los datos desde la API usando el token guardado
 * 
 * @param repository Repository para acceder a los datos
 */
class ProfileViewModel(
    private val repository: UserRepository
) : ViewModel() {

    // StateFlow para el estado del perfil
    private val _profileState = MutableStateFlow<Result<User>?>(null)
    val profileState: StateFlow<Result<User>?> = _profileState

    /**
     * Cargar el perfil del usuario
     * 
     * @param userId ID del usuario a cargar
     * @param token Token de autenticación
     */
    fun cargarPerfil(userId: Long, token: String) {
        // Validar que el token no esté vacío
        if (token.isBlank()) {
            _profileState.value = Result.Error("No hay token de autenticación")
            return
        }

        // Ejecutar en una coroutine
        viewModelScope.launch {
            // Mostrar loading
            _profileState.value = Result.Loading

            // Llamar al repository
            val user = repository.getProfile(userId, token)

            // Actualizar estado según el resultado
            if (user != null) {
                // Success - Perfil cargado
                _profileState.value = Result.Success(user)
            } else {
                // Error - No se pudo cargar
                _profileState.value = Result.Error("Error al cargar el perfil. Intenta nuevamente.")
            }
        }
    }

    /**
     * Limpiar el estado
     */
    fun limpiarEstado() {
        _profileState.value = null
    }
}

/**
 * FLUJO DE LA PANTALLA DE PERFIL:
 * 
 * 1. ProfileActivity se crea
 * 2. Obtiene el token del TokenManager
 * 3. Obtiene el userId del Intent o del usuario guardado
 * 4. Llama a viewModel.cargarPerfil(userId, token)
 * 5. El ViewModel hace la petición al servidor
 * 6. La Activity observa el estado:
 *    - Loading: muestra ProgressBar
 *    - Success: muestra los datos del usuario (nombre, email, roles, etc.)
 *    - Error: muestra mensaje de error
 */
