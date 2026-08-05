package com.jmanrique.testandrickmorty.data.remote

import com.jmanrique.testandrickmorty.data.remote.dto.CharacterDto
import com.jmanrique.testandrickmorty.data.remote.dto.CharacterResponseDto
import com.jmanrique.testandrickmorty.data.remote.dto.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickMortyApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
        @Query("gender") gender: String? = null
    ): CharacterResponseDto

    @GET("character/{id}")
    suspend fun getCharacterById(
        @Path("id") id: Int
    ): CharacterDto

    @GET("episode/{ids}")
    suspend fun getEpisodesByIds(
        @Path("ids") ids: String
    ): List<EpisodeDto>
}
