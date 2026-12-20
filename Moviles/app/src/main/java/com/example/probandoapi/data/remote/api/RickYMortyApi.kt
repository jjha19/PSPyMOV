package com.example.probandoapi.data.remote.api

import com.example.probandoapi.domain.model.RMCharacter
import retrofit2.http.GET
import retrofit2.http.Path

interface RickYMortyApi {

    @GET("character")
    suspend fun getCharacters(): List<RMCharacter>

    @GET(value = "character/{id}")
    suspend fun getCharacter(@Path (value = "id") id: Int) : RMCharacter


}