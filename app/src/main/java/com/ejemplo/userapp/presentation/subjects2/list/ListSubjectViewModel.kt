package com.ejemplo.userapp.presentation.subjects2.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.userapp.data.models.SubjectResponse
import com.ejemplo.userapp.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.ejemplo.userapp.data.models.Result


class ListSubjectViewModel(private val subjectRepository: SubjectRepository) : ViewModel(){

    private val _listSubjectState  = MutableStateFlow<Result<List<SubjectResponse>>?>(null)
    val listSubjectState : StateFlow<Result<List<SubjectResponse>>?> = _listSubjectState


    fun listarSubjects() {
        viewModelScope.launch {
            _listSubjectState.value = Result.Loading
            try {
                val result = subjectRepository.findAll(query = null) // Pasa null para obtener todos los registros
                if (result.isNotEmpty()) {
                    _listSubjectState.value = Result.Success(result)
                } else {
                    _listSubjectState.value = Result.Error("No hay materias")
                }
            } catch (e: Exception) {
                _listSubjectState.value = Result.Error(e.message ?: "Error al listar materias")
            }
        }
    }
    fun deleteSubject(subjectId: Long) {
        viewModelScope.launch {
            try {
                subjectRepository.delete(subjectId)
                // Recargar la lista después de eliminar
                listarSubjects()
            } catch (e: Exception) {
                _listSubjectState.value = Result.Error(e.message ?: "Error al eliminar materia")
            }
        }
    }
    fun buscarSubjects(query: String?) {
        viewModelScope.launch {
            _listSubjectState.value = Result.Loading
            try {
                val result = subjectRepository.findAll(query)
                if (result.isNotEmpty()) {
                    _listSubjectState.value = Result.Success(result)
                } else {
                    _listSubjectState.value = Result.Error("No se encontraron materias")
                }
            } catch (e: Exception) {
                _listSubjectState.value = Result.Error(e.message ?: "Error al buscar materias")
            }
        }
    }


}