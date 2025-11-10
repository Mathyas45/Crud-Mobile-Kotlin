package com.ejemplo.userapp.presentation.teachers.List

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.Result
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.domain.repository.TeacherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ListTeacherViewModel(private val teacherRepository: TeacherRepository) : ViewModel() {//viewModel() significa que hereda de ViewModel es una clase que maneja datos para la UI
    private val _listTeacherState = MutableStateFlow<Result<List<TeacherResponse>>?>(null)
    val listTeacherState: StateFlow<Result<List<TeacherResponse>>?> = _listTeacherState

    fun listarTeachers() {
        viewModelScope.launch {
            _listTeacherState.value = Result.Loading
            try {
                val result = teacherRepository.findAll(query = null) // Pasa null para obtener todos los registros
                if (result.isNotEmpty()) {
                    _listTeacherState.value = Result.Success(result)
                } else {
                    _listTeacherState.value = Result.Error("No hay profesores disponibles")
                }
            } catch (e: Exception) {
                _listTeacherState.value = Result.Error(e.message ?: "Error al listar profesores")
            }
        }
    }

    fun deleteTeacher(teacherId: Long) {
        viewModelScope.launch {
            try {
                teacherRepository.delete(teacherId)
                // Recargar la lista después de eliminar
                listarTeachers()
            } catch (e: Exception) {
                _listTeacherState.value = Result.Error(e.message ?: "Error al eliminar profesor")
            }
        }
    }


    fun buscarTeachers(query: String?) {
        viewModelScope.launch {
            _listTeacherState.value = Result.Loading
            try {
                val result = teacherRepository.findAll(query)
                if (result.isNotEmpty()) {
                    _listTeacherState.value = Result.Success(result)
                } else {
                    _listTeacherState.value = Result.Error("No se encontraron profesores")
                }
            } catch (e: Exception) {
                _listTeacherState.value = Result.Error(e.message ?: "Error al buscar profesores")
            }
        }
    }

}