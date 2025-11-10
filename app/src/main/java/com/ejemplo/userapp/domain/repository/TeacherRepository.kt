package com.ejemplo.userapp.domain.repository

import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.models.UpdateTeacherRequest

interface TeacherRepository {
    suspend fun create(createTeacherRequest: CreateTeacherRequest): TeacherResponse?

    suspend fun findAll(query: String?): List<TeacherResponse> // Cambiado de Query a String?

    suspend fun findById(id: Long): TeacherResponse

    suspend fun update(id: Long, updateTeacherRequest: UpdateTeacherRequest): TeacherResponse?

    suspend fun delete(id: Long): Boolean
}