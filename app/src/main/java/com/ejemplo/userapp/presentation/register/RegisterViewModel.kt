package com.ejemplo.userapp.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.CreateUserRequest
import com.ejemplo.userapp.data.models.LoginResponse
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * VIEWMODEL para la pantalla de REGISTRO
 * 
 * Similar a LoginViewModel, pero para crear nuevos usuarios
 * Maneja la validación de más campos (nombre, apellido, teléfono, etc.)
 * 
 * @param repository Repository para acceder a los datos
 */
class RegisterViewModel(
    private val repository: UserRepository
) : ViewModel() {

    // StateFlow para el estado del registro
    private val _registerState = MutableStateFlow<Result<LoginResponse>?>(null) //  esto ser pone con guien bajo  _registerState para indicar que es privado es de solo lectura desde fuera
    val registerState: StateFlow<Result<LoginResponse>?> = _registerState

    /**
     * Función para REGISTRAR un nuevo usuario
     * 
     * @param name Nombre del usuario
     * @param lastName Apellido del usuario
     * @param email Email del usuario
     * @param phone Teléfono del usuario
     * @param password Contraseña
     * @param confirmPassword Confirmación de contraseña
     */
    fun register(
        name: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ) {
        // Validar todos los campos
        if (!validarCampos(name, lastName, email, phone, password, confirmPassword)) {
            return // Si la validación falla, no continuar
        }

        // Ejecutar el registro en una coroutine
        viewModelScope.launch {
            // Mostrar loading
            _registerState.value = Result.Loading

            // Crear el objeto de petición
            val createUserRequest = CreateUserRequest(
                name = name.trim(),
                lastName = lastName.trim(),
                email = email.trim(),
                phone = phone.trim(),
                password = password
            )

            // Llamar al repository
            val response = repository.register(createUserRequest)

            // Actualizar estado según el resultado
            if (response != null) {
                // Success - Registro exitoso
                _registerState.value = Result.Success(response)
            } else {
                // Error - Registro falló
                _registerState.value = Result.Error("Error al registrar usuario. El email podría estar en uso.")
            }
        }
    }

    /**
     * VALIDAR todos los campos del formulario de registro
     */
    private fun validarCampos(
        name: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        // Validar nombre
        if (name.isBlank()) {
            _registerState.value = Result.Error("El nombre es requerido")
            return false
        }

        if (name.length < 2) {
            _registerState.value = Result.Error("El nombre debe tener al menos 2 caracteres")
            return false
        }

        // Validar apellido
        if (lastName.isBlank()) {
            _registerState.value = Result.Error("El apellido es requerido")
            return false
        }

        if (lastName.length < 2) {
            _registerState.value = Result.Error("El apellido debe tener al menos 2 caracteres")
            return false
        }

        // Validar email
        if (email.isBlank()) {
            _registerState.value = Result.Error("El email es requerido")
            return false
        }

        if (!email.contains("@") || !email.contains(".")) {
            _registerState.value = Result.Error("Email inválido")
            return false
        }

        // Validar teléfono
        if (phone.isBlank()) {
            _registerState.value = Result.Error("El teléfono es requerido")
            return false
        }

        if (phone.length < 7) {
            _registerState.value = Result.Error("Teléfono inválido")
            return false
        }

        // Validar contraseña
        if (password.isBlank()) {
            _registerState.value = Result.Error("La contraseña es requerida")
            return false
        }

        if (password.length < 6) {
            _registerState.value = Result.Error("La contraseña debe tener al menos 6 caracteres")
            return false
        }

        // Validar confirmación de contraseña
        if (confirmPassword.isBlank()) {
            _registerState.value = Result.Error("Debes confirmar la contraseña")
            return false
        }

        // Validar que las contraseñas coincidan
        if (password != confirmPassword) {
            _registerState.value = Result.Error("Las contraseñas no coinciden")
            return false
        }

        // Todo válido
        return true
    }

    /**
     * Limpiar el estado
     */
    fun limpiarEstado() {
        _registerState.value = null
    }
}
