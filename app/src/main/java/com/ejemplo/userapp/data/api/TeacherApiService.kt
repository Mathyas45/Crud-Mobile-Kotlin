package com.ejemplo.userapp.data.api

import com.ejemplo.userapp.data.models.CreateTeacherRequest
import com.ejemplo.userapp.data.models.TeacherResponse
import com.ejemplo.userapp.data.models.UpdateTeacherRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TeacherApiService {

    @POST("teachers/create")
    suspend fun create(
        @Body createTeacherRequest: CreateTeacherRequest
    ): Response<TeacherResponse>

    @GET("teachers")
    suspend fun findAll(
        @Query("nombre") nombre: String? = null,
        @Query("apellido") apellido: String? = null
    ): Response<List<TeacherResponse>>

    @GET("teachers/{id}")
    suspend fun findById(@Path("id") id: Long): Response<TeacherResponse>

    @PUT("teachers/update/{id}")
    suspend fun update(
        @Path("id") id: Long,
        @Body updateTeacherRequest: UpdateTeacherRequest
    ): Response<TeacherResponse>

    @DELETE("teachers/delete/{id}")
    suspend fun delete(@Path("id") id: Long): Response<Void>


}