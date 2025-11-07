package com.ejemplo.userapp.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.LoginRequest
import com.ejemplo.userapp.data.models.LoginResponse
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * VIEWMODEL para la pantalla de LOGIN
 * 
 * En MVVM, el ViewModel:
 * - Contiene la LÓGICA de la pantalla (validaciones, llamadas al repository)
 * - Maneja el ESTADO de la UI (loading, error, success)
 * - Sobrevive a cambios de configuración (rotación de pantalla)
 * - NO tiene referencia a la View (Activity/Fragment)
 * 
 * La View (Activity) OBSERVA el estado y se actualiza automáticamente
 * 
 * @param repository Repository para acceder a los datos
 */
class LoginViewModel(
    private val repository: UserRepository
) : ViewModel() {

    // StateFlow para el estado del login
    // MutableStateFlow = se puede modificar dentro del ViewModel
    // StateFlow = solo lectura desde fuera (la Activity solo puede observar)
    private val _loginState = MutableStateFlow<Result<LoginResponse>?>(null)
    
    // Exponemos la versión de solo lectura a la Activity
    val loginState: StateFlow<Result<LoginResponse>?> = _loginState

    /**
     * Función para INICIAR SESIÓN
     * 
     * Valida los campos y hace la petición al repository
     * Actualiza el estado según el resultado
     * 
     * @param email Email del usuario
     * @param password Contraseña del usuario
     */
    fun login(email: String, password: String) {
        // Validar campos antes de hacer la petición
        if (!validarCampos(email, password)) {
            return // Si la validación falla, no continuar
        }

        // viewModelScope.launch = ejecuta código en una coroutine que es un contexto de ejecución asíncrono
        // viewModelScope = scope ligado al ciclo de vida del ViewModel
        // Se cancela automáticamente cuando el ViewModel se destruye
        viewModelScope.launch {
            // Actualizar estado a Loading (mostrar indicador de carga)
            _loginState.value = Result.Loading

            // Crear el objeto de petición
            val loginRequest = LoginRequest(
                email = email.trim(),        // trim() quita espacios en blanco
                password = password
            )

            // Llamar al repository (suspend function, se ejecuta en background)
            val response = repository.login(loginRequest)

            // Actualizar el estado según el resultado
            if (response != null) {
                // Success - Login exitoso
                _loginState.value = Result.Success(response)
            } else {
                // Error - Login falló
                _loginState.value = Result.Error("Error al iniciar sesión. Verifica tus credenciales.")
            }
        }
    }

    /**
     * VALIDAR campos del formulario
     * 
     * @param email Email a validar
     * @param password Contraseña a validar
     * @return true si es válido, false si no
     */
    private fun validarCampos(email: String, password: String): Boolean {
        // Validar que el email no esté vacío
        if (email.isBlank()) {
            _loginState.value = Result.Error("El email es requerido")
            return false
        }

        // Validar formato de email básico (contiene @)
        if (!email.contains("@")) {
            _loginState.value = Result.Error("Email inválido")
            return false
        }

        // Validar que la contraseña no esté vacía
        if (password.isBlank()) {
            _loginState.value = Result.Error("La contraseña es requerida")
            return false
        }

        // Validar longitud mínima de contraseña
        if (password.length < 6) {
            _loginState.value = Result.Error("La contraseña debe tener al menos 6 caracteres")
            return false
        }

        // Todo válido
        return true
    }

    /**
     * LIMPIAR el estado
     * 
     * Útil para resetear el estado después de mostrar un error
     * o navegar a otra pantalla
     */
    fun limpiarEstado() {
        _loginState.value = null
    }
}

/**
 * CÓMO FUNCIONA VIEWMODEL + STATEFLOW:
 * 
 * 1. La Activity llama a viewModel.login(email, password)
 * 
 * 2. El ViewModel valida y actualiza el estado a Loading
 * 
 * 3. El StateFlow emite el nuevo estado
 * 
 * 4. La Activity (que está observando) recibe Loading y muestra un ProgressBar
 * 
 * 5. El ViewModel llama al Repository (en background)
 * 
 * 6. El Repository devuelve el resultado
 * 
 * 7. El ViewModel actualiza el estado a Success o Error
 * 
 * 8. La Activity recibe el nuevo estado y actualiza la UI:
 *    - Success: navega a ProfileActivity
 *    - Error: muestra un mensaje de error
 * 
 * TODO ESTO ES REACTIVO - la UI se actualiza automáticamente cuando cambia el estado
 */
