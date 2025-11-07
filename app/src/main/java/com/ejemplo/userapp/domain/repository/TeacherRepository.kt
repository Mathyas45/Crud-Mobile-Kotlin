package com.ejemplo.userapp.domain.repository

import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.Teacher
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.models.UpdateTeacherRequest
import retrofit2.Response

interface TeacherRepository {
    suspend fun create(createTeacherRequest: CreateTeacherRequest): TeacherResponse?

    suspend fun findAll(nombre: String?, apellido: String?): List<TeacherResponse>

    suspend fun findById(id: Long): TeacherResponse

    suspend fun update(id: Long, updateTeacherRequest: UpdateTeacherRequest): TeacherResponse?

    suspend fun delete(id: Long): Boolean

}