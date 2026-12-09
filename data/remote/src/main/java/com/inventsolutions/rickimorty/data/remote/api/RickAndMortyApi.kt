package com.inventsolutions.rickimorty.data.remote.api

import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.CharacterPageDto
import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
        @Query("species") species: String? = null,
        @Query("gender") gender: String? = null
    ): CharacterPageDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") characterId: Int): CharacterDto

    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") episodeIds: String): JsonElement
}