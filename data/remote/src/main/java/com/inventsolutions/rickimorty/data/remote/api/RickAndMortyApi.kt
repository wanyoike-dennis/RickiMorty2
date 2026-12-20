package com.inventsolutions.rickimorty.data.remote.api
import com.inventsolutions.rickimorty.data.remote.dto.CharacterDto
import com.inventsolutions.rickimorty.data.remote.dto.CharacterPageDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodeDto
import com.inventsolutions.rickimorty.data.remote.dto.EpisodePageDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationDto
import com.inventsolutions.rickimorty.data.remote.dto.LocationPageDto
import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int, @Query("name") name: String? = null,
        @Query("status") status: String? = null, @Query("species") species: String? = null,
        @Query("gender") gender: String? = null): CharacterPageDto
    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") characterId: Int): CharacterDto
    @GET("episode")
    suspend fun getEpisodePage(@Query("page") page: Int, @Query("name") name: String? = null,
        @Query("episode") episode: String? = null): EpisodePageDto
    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") episodeId: Int): EpisodeDto
    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") episodeIds: String): JsonElement
    @GET("location")
    suspend fun getLocations(@Query("page") page: Int, @Query("name") name: String? = null,
        @Query("type") type: String? = null, @Query("dimension") dimension: String? = null): LocationPageDto
    @GET("location/{id}")
    suspend fun getLocation(@Path("id") locationId: Int): LocationDto
    @GET("character/{ids}")
    suspend fun getCharactersByIds(@Path("ids") characterIds: String): JsonElement
}
