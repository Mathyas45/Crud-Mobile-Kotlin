package com.ejemplo.userapp.data.repository

import com.ejemplo.userapp.data.api.TeacherApiService
import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.models.UpdateTeacherRequest
import com.ejemplo.userapp.data.utils.ErrorParser
import com.ejemplo.userapp.domain.repository.TeacherRepository

class TeacherRepositoryImpl(private val teacherApiService: TeacherApiService) : TeacherRepository {

    override suspend fun create(createTeacherRequest: CreateTeacherRequest): TeacherResponse? {
        return try {
            val response = teacherApiService.create(createTeacherRequest)
            if (response.isSuccessful) {
                response.body() ?: return null
            } else {
                throw Exception(ErrorParser.parseError(response))//esto llama o nos sirve para manejar errores cuando la respuesta no es exitosa
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun findAll(nombre: String?, apellido: String?): List<TeacherResponse> {
        val response = teacherApiService.findAll(nombre, apellido)
        if (response.isSuccessful) {
            return response.body() ?: emptyList()
        } else {
            throw Exception("Error al obtener profesores: ${response.code()} ${response.message()}")
        }
    }

    override suspend fun findById(id: Long): TeacherResponse {
        val response = teacherApiService.findById(id)
        if (response.isSuccessful) {
            val body = response.body() ?: throw Exception("Respuesta vacía al obtener el profesor")
            return body
        }
        else {
            throw Exception("Error al obtener el profesor: ${response.code()} ${response.message()}")
        }
    }

    override suspend fun update(id: Long, updateTeacherRequest: UpdateTeacherRequest): TeacherResponse? {
        return try {
            val response = teacherApiService.update(id, updateTeacherRequest)
            if (response.isSuccessful) {
                response.body() ?: return null
            } else {
                throw Exception(ErrorParser.parseError(response))
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun delete(id: Long): Boolean {
        val response = teacherApiService.delete(id)
        if (!response.isSuccessful) {
            throw Exception("Error al eliminar el profesor: ${response.code()} ${response.message()}")
        }
        return true
    }


}