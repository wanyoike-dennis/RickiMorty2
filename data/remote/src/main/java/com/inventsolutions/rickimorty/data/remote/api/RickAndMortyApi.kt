package com.inventsolutions.rickimorty.data.remote.api

import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.CharacterPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int
    ): CharacterPageDto

    @GET("character/{id}")
    suspend fun getCharacter(
        @Path("id") characterId: Int
    ): CharacterDto
}
