package com.ejemplo.userapp.presentation.subjects2.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.CreateSubjectRequest
import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.SubjectResponse
import com.ejemplo.userapp.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.UpdateSubjectRequest
import kotlinx.coroutines.launch


class CreateSubjectViewModel(private val subjectRepository: SubjectRepository) : ViewModel(){

    // StateFlow para el estado del registro
    private val _createSubjectState =  MutableStateFlow<Result<SubjectResponse>?>(null)
    val createSubjectState : StateFlow<Result<SubjectResponse>?> = _createSubjectState

    fun create (subjectRequest: CreateSubjectRequest) {
        val name = subjectRequest.name
        val code = subjectRequest.code
        val credits = subjectRequest.credits
        val description = subjectRequest.description
        val hoursPerWeek = subjectRequest.hoursPerWeek
        val semester = subjectRequest.semester
        val id_teacher = subjectRequest.id_teacher
        //imprimir los valores

        // Validar campos
        if (!validarCampos(name, code, credits, description, hoursPerWeek)) {
            return
        }
        // Ejecutar el registro en una coroutine
        viewModelScope.launch {
            _createSubjectState.value = Result.Loading
            val createSubjectRequest = CreateSubjectRequest(
                name = name.trim(),
                code = code.trim(),
                credits = credits,
                description = description.trim(),
                hoursPerWeek = hoursPerWeek,
                semester = semester,
                id_teacher = id_teacher
            )
            try {
                // Llamar al repository
                val result = subjectRepository.create(createSubjectRequest)
                // Actualizar el estado según el resultado
                if (result != null) {
                    _createSubjectState.value = Result.Success(result)
                } else {
                    _createSubjectState.value = Result.Error("Error al crear la materia")
                }
            }catch (e: Exception) {
                _createSubjectState.value = Result.Error(e.message ?: "Error al crear la materia")
            }
        }

    }
    fun editar( subjectId: Long, updateSubjectRequest: UpdateSubjectRequest) {
        if (!validarCampos(
                updateSubjectRequest.name,
                updateSubjectRequest.code,
                updateSubjectRequest.credits,
                updateSubjectRequest.description,
                updateSubjectRequest.hoursPerWeek,
                updateSubjectRequest.semester,
                updateSubjectRequest.teacher_id
            )) {
            return
        }
        viewModelScope.launch {
            _createSubjectState.value = Result.Loading
            try {
                val result = subjectRepository.update(subjectId, updateSubjectRequest)
                if (result != null) {
                    _createSubjectState.value = Result.Success(result)
                } else {
                    _createSubjectState.value = Result.Error("Error al actualizar la materia")
                }
            } catch (e: Exception) {
                _createSubjectState.value = Result.Error(e.message ?: "Error al actualizar la materia")
            }
        }
    }

    suspend fun findSubjectById(subjectId: Long): SubjectResponse? {
        return try {
            subjectRepository.findById(subjectId)
        } catch (e: Exception) {
            _createSubjectState.value = Result.Error(e.message ?: "Error al obtener la materia")
            null
        }
    }

    suspend fun findSubjects(): List<SubjectResponse>? {
        return try {
            subjectRepository.findAll(null)
        } catch (e: Exception) {
            _createSubjectState.value = Result.Error(e.message ?: "Error al obtener las materias")
            null
        }
    }


    private fun validarCampos(
        name: String,
        code: String,
        credits: Int,
        description: String,
        hoursPerWeek : Int,
        semester : Int = 0,
        teacher_id : Long = 0

    ): Boolean {
        if (name.isBlank()) {
            _createSubjectState.value = Result.Error("El nombre es obligatorio")
            return false
        }
        if (code.isBlank()) {
            _createSubjectState.value = Result.Error("El código es obligatorio")
            return false
        }
        if (credits <= 0) {
            _createSubjectState.value = Result.Error("Los créditos deben ser mayores a 0")
            return false
        }
        if (description.isBlank()) {
            _createSubjectState.value = Result.Error("La descripción es obligatoria")
            return false
        }
        if( hoursPerWeek <= 0){
            _createSubjectState.value = Result.Error("Las horas por semana deben ser mayores a 0")
            return false
        }
        if( semester < 0){
            _createSubjectState.value = Result.Error("El semestre no puede ser negativo")
            return false
        }
        return true
    }






}