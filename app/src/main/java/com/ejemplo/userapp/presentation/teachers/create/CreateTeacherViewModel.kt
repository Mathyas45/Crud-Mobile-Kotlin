package com.ejemplo.userapp.presentation.teachers.create

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.models.UpdateTeacherRequest
import com.ejemplo.userapp.domain.repository.TeacherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CreateTeacherViewModel (private val teacherRepository: TeacherRepository) : ViewModel() {

    // StateFlow para el estado del registro
    private val _createTeacherState = MutableStateFlow<Result<TeacherResponse>?>(null) //  esto ser pone con guien bajo  _registerState para indicar que es privado es de solo lectura desde fuera
    val createTeacherState: StateFlow<Result<TeacherResponse>?> = _createTeacherState

    fun create (teacherRequest: CreateTeacherRequest) {
        val firstName = teacherRequest.firstName
        val lastName = teacherRequest.lastName
        val email = teacherRequest.email
        val phone = teacherRequest.phone
        val specialization = teacherRequest.specialization
        val yearsOfExperience = teacherRequest.yearsOfExperience
        val salary = teacherRequest.salary

        // Validar campos
        if (!validarCampos(firstName, lastName, email, phone, specialization, yearsOfExperience, salary)) {
            return
        }

        // Ejecutar el registro en una coroutine
        viewModelScope.launch {
            _createTeacherState.value = Result.Loading
            // Crear el objeto de petición
            val createTeacherRequest = CreateTeacherRequest(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                email = email.trim(),
                phone = phone.trim(),
                specialization = specialization.trim(),
                yearsOfExperience = yearsOfExperience,
                salary = salary
            )
            try {
                // Llamar al repository
                val result = teacherRepository.create(createTeacherRequest)
                // Actualizar el estado según el resultado
                if (result != null) {
                    _createTeacherState.value = Result.Success(result)
                } else {
                    _createTeacherState.value = Result.Error("Error al crear el profesor")
                }
            } catch (e: Exception) {
                _createTeacherState.value = Result.Error(e.message ?: "Error al crear el profesor")
            }
        }
    }

    fun editar(teacherId: Long, updateTeacherRequest: UpdateTeacherRequest){

        val firstName = updateTeacherRequest.firstName
        val lastName = updateTeacherRequest.lastName
        val email = updateTeacherRequest.email
        val phone = updateTeacherRequest.phone
        val specialization = updateTeacherRequest.specialization
        val yearsOfExperience = updateTeacherRequest.yearsOfExperience
        val salary = updateTeacherRequest.salary
        // Validar campos
        if (!validarCampos(firstName, lastName, email, phone, specialization, yearsOfExperience, salary)) {
            return
        }
        viewModelScope.launch {
            _createTeacherState.value = Result.Loading
            try {
                val result = teacherRepository.update(teacherId, updateTeacherRequest)
                if (result != null) {
                    _createTeacherState.value = Result.Success(result)
                } else {
                    _createTeacherState.value = Result.Error("Error al actualizar el profesor")
                }
            } catch (e: Exception) {
                _createTeacherState.value = Result.Error(e.message ?: "Error al actualizar el profesor")
            }
        }
    }

    private fun validarCampos(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        specialization: String,
        yearsOfExperience: Int,
        salary: Double
    ): Boolean {
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || specialization.isBlank()) {
            _createTeacherState.value = Result.Error("Todos los campos son obligatorios")
            return false
        }
        //validar el formato del phone con pattern
        if (!Patterns.PHONE.matcher(phone).matches()) {
            _createTeacherState.value = Result.Error("El número de teléfono no es válido")
            return false
        }
        if (phone.length < 9 || phone.length > 15) {
            _createTeacherState.value = Result.Error("El número de teléfono debe tener entre 9 y 15 dígitos")
            return false
        }

        if (yearsOfExperience < 0) {
            _createTeacherState.value = Result.Error("Los años de experiencia no pueden ser negativos")
            return false
        }
        if (salary < 0) {
            _createTeacherState.value = Result.Error("El salario no puede ser negativo")
            return false
        }
        return true

    }

    fun limpiarEstado() {
        _createTeacherState.value = null
    }

    suspend fun findTeacherById(teacherId: Long): TeacherResponse? {
        return try {
            teacherRepository.findById(teacherId)
        } catch (e: Exception) {
            null
        }
    }
}

