package com.ejemplo.userapp.data.repository

import com.ejemplo.userapp.data.api.SubjectApiService
import com.ejemplo.userapp.data.models.CreateSubjectRequest
import com.ejemplo.userapp.data.models.SubjectResponse
import com.ejemplo.userapp.data.models.UpdateSubjectRequest
import com.ejemplo.userapp.domain.repository.SubjectRepository

class SubjectRepositoryImpl(private val subjectApiService: SubjectApiService): SubjectRepository { //esta clase implementa la interfaz SubjectRepository, jala subjectApiService para hacer las llamadas a la API y subjectRepositoryImpl se encarga de implementar los metodos definidos en la interfaz SubjectRepository

    override suspend fun create(createSubjectRequest: CreateSubjectRequest): SubjectResponse? {
        return try {
            val response = subjectApiService.create(createSubjectRequest)
            if (response.isSuccessful) {
                response.body() ?: return null
            } else {
                throw Exception(com.ejemplo.userapp.data.utils.ErrorParser.parseError(response))
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun findAll(name: String?, code: String?): List<SubjectResponse> {
        val response = subjectApiService.findAll(name, code)
        if (response.isSuccessful) {
            return response.body() ?: emptyList()
        } else {
            throw Exception("Error al obtener materias: ${response.code()} ${response.message()}")
        }
    }

    override suspend fun findById(id: Long): SubjectResponse {
        val response = subjectApiService.findById(id)
        if (response.isSuccessful) {
            val body = response.body() ?: throw Exception("Respuesta vacía al obtener la materia")
            return body
        } else {
            throw Exception("Error al obtener la materia: ${response.code()} ${response.message()}")
        }
    }

    override suspend fun update(id: Long, updateSubjectRequest: UpdateSubjectRequest): SubjectResponse? {
        return try {
            val response = subjectApiService.update(id, updateSubjectRequest)
            if (response.isSuccessful) {
                response.body() ?: return null
            } else {
                throw Exception(com.ejemplo.userapp.data.utils.ErrorParser.parseError(response))
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun delete(id: Long): Boolean {
        val response = subjectApiService.delete(id)
        if (!response.isSuccessful) {
            throw Exception("Error al eliminar la materia: ${response.code()} ${response.message()}")
        }
        return true
    }


}