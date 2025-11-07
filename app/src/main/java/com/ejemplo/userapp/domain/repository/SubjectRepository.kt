package com.ejemplo.userapp.domain.repository

import com.ejemplo.userapp.data.models.CreateSubjectRequest
import com.ejemplo.userapp.data.models.SubjectResponse
import com.ejemplo.userapp.data.models.UpdateSubjectRequest

interface SubjectRepository {//lo que hace diferente a una interfaz es que no tiene implementacion es decir no tiene cuerpo en sus metodos, solo la firma del metodo sirve para definir un contrato que las clases que implementen esta interfaz deben cumplir

    suspend fun create(createSubjectRequest: CreateSubjectRequest ): SubjectResponse?

    suspend fun findAll(name: String?, code: String?): List<SubjectResponse>

    suspend fun findById(id: Long): SubjectResponse

    suspend fun update(id: Long, updateSubjectRequest: UpdateSubjectRequest): SubjectResponse?

    suspend fun delete(id: Long): Boolean


}