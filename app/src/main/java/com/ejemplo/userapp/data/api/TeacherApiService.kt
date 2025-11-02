package com.ejemplo.userapp.data.api

import com.ejemplo.userapp.data.models.CreateTeacherRequest
import retrofit2.http.POST

interface TeacherApiService {
    @POST("teachers/create")
    suspend fun create(
        @Body createTeacherRequest: CreateTeacherRequest
    )

}