package com.example.groeiproject.data

import com.example.groeiproject.model.Developer
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface DeveloperApiService {
    @GET("developers")
    suspend fun getDevelopers(): List<Developer>

    @POST("developers")
    suspend fun addDevelopers(
        @Body developer: Developer
    ): Response<Developer>

    @DELETE("developers/{id}")
    suspend fun deleteDevelopers(
        @Path("id") id: String
    ): Response<Unit>

    @PUT("developers/{id}")
    suspend fun setDevelopers(
        @Path("id") id: String,
        @Body developer: Developer
    ): Response<Developer>


}