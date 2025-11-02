package com.ejemplo.userapp.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.User
import com.ejemplo.userapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * VIEWMODEL para la pantalla de EDITAR PERFIL
 * 
 * Permite actualizar nombre, apellido, teléfono e imagen del usuario
 * Maneja el envío de archivos (multipart/form-data)
 * 
 * @param repository Repository para acceder a los datos
 */
class EditProfileViewModel(
    private val repository: UserRepository
) : ViewModel() {

    // StateFlow para el estado de la actualización
    private val _updateState = MutableStateFlow<Result<User>?>(null)
    val updateState: StateFlow<Result<User>?> = _updateState

    /**
     * Actualizar el perfil del usuario
     * 
     * @param userId ID del usuario
     * @param token Token de autenticación
     * @param name Nuevo nombre
     * @param lastName Nuevo apellido
     * @param phone Nuevo teléfono
     * @param imageFile Archivo de imagen (opcional - puede ser null)
     */
    fun actualizarPerfil(
        userId: Long,
        token: String,
        name: String,
        lastName: String,
        phone: String,
        imageFile: File?
    ) {
        // Validar campos
        if (!validarCampos(name, lastName, phone)) {
            return
        }

        // Ejecutar en una coroutine
        viewModelScope.launch {
            // Mostrar loading
            _updateState.value = Result.Loading

            // Convertir los campos a RequestBody (requerido por multipart)
            // "text/plain" es el tipo MIME para texto simple
            val nameBody = name.trim().toRequestBody("text/plain".toMediaTypeOrNull())
            val lastNameBody = lastName.trim().toRequestBody("text/plain".toMediaTypeOrNull())
            val phoneBody = phone.trim().toRequestBody("text/plain".toMediaTypeOrNull())

            // Convertir el archivo de imagen a MultipartBody.Part (si existe)
            val imagePart = imageFile?.let { file ->
                // asRequestBody convierte el File a RequestBody
                // "image/*" es el tipo MIME para imágenes
                val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                
                // Crear la parte multipart con el nombre del campo "file"
                MultipartBody.Part.createFormData("file", file.name, requestBody)
            }

            // Llamar al repository
            val user = repository.updateProfile(
                userId = userId,
                token = token,
                name = nameBody,
                lastName = lastNameBody,
                phone = phoneBody,
                image = imagePart
            )

            // Actualizar estado según el resultado
            if (user != null) {
                // Success - Perfil actualizado
                _updateState.value = Result.Success(user)
            } else {
                // Error - No se pudo actualizar
                _updateState.value = Result.Error("Error al actualizar el perfil. Intenta nuevamente.")
            }
        }
    }

    /**
     * VALIDAR campos del formulario
     */
    private fun validarCampos(name: String, lastName: String, phone: String): Boolean {
        // Validar nombre
        if (name.isBlank()) {
            _updateState.value = Result.Error("El nombre es requerido")
            return false
        }

        if (name.length < 2) {
            _updateState.value = Result.Error("El nombre debe tener al menos 2 caracteres")
            return false
        }

        // Validar apellido
        if (lastName.isBlank()) {
            _updateState.value = Result.Error("El apellido es requerido")
            return false
        }

        if (lastName.length < 2) {
            _updateState.value = Result.Error("El apellido debe tener al menos 2 caracteres")
            return false
        }

        // Validar teléfono
        if (phone.isBlank()) {
            _updateState.value = Result.Error("El teléfono es requerido")
            return false
        }

        if (phone.length < 7) {
            _updateState.value = Result.Error("Teléfono inválido")
            return false
        }

        // Todo válido
        return true
    }

    /**
     * Limpiar el estado
     */
    fun limpiarEstado() {
        _updateState.value = null
    }
}

///**
// * MULTIPART/FORM-DATA - ¿Qué es?
// *
// * Es un tipo de contenido HTTP que permite enviar:
// * - Campos de texto normales (nombre, apellido, etc.)
// * - Archivos binarios (imágenes, PDFs, etc.)
// *
// * En Retrofit/OkHttp:
// * 1. Campos de texto → RequestBody con tipo "text/plain"
// * 2. Archivos → MultipartBody.Part con tipo "image/*", "application/pdf", etc.
// *
// * El servidor recibe todo junto en una sola petición
// */
