package com.example.groeiproject.data

import com.example.groeiproject.model.Game
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface GameApiService {
    @GET("games")
    suspend fun getGames(): List<Game>

    @POST("games")
    suspend fun addGames(
        @Body game: Game
    ): Response<Game>

    @DELETE("games/{id}")
    suspend fun deleteGame(
        @Path("id") id: String
    ): Response<Unit>

    @PUT("games/{id}")
    suspend fun setGames(
        @Path("id") id: String,
        @Body game: Game
    ): Response<Game>
}