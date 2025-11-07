package com.ejemplo.userapp.data.api

import com.ejemplo.userapp.data.models.CreateSubjectRequest
import com.ejemplo.userapp.data.models.SubjectResponse
import com.ejemplo.userapp.data.models.UpdateSubjectRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SubjectApiService {

    @POST("subjects/create")
    suspend fun create(
        @Body createSubjectRequest: CreateSubjectRequest
    ): Response<SubjectResponse>

    @GET("subjects")
    suspend fun findAll(
        @Query("name") name: String? = null,
        @Query("code") code: String? = null
    ): Response<List<SubjectResponse>>

    @GET("subjects/{id}")
    suspend fun findById(@Path("id") id: Long): Response<SubjectResponse>

    @PUT("subjects/update/{id}")
    suspend fun update(
        @Path("id") id: Long,
        @Body updateSubjectRequest: UpdateSubjectRequest
    ): Response<SubjectResponse>

    @DELETE("subjects/delete/{id}")
    suspend fun delete(@Path("id") id: Long): Response<Void>

}