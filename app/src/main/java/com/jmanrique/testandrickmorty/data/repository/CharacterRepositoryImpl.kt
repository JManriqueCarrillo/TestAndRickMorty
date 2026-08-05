package com.jmanrique.testandrickmorty.data.repository

import com.google.gson.Gson
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.data.local.dao.FavoriteCharacterDao
import com.jmanrique.testandrickmorty.data.local.entity.CharacterEntity
import com.jmanrique.testandrickmorty.data.remote.RickMortyApi
import com.jmanrique.testandrickmorty.data.remote.dto.EpisodeDto
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.model.Episode
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import com.jmanrique.testandrickmorty.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import retrofit2.HttpException

class CharacterRepositoryImpl @Inject constructor(
    private val api: RickMortyApi,
    private val favoriteDao: FavoriteCharacterDao
) : BaseRepository(), CharacterRepository {

    override suspend fun getCharacters(
        page: Int,
        filters: CharacterFilters
    ): Either<Failure, List<Character>> {
        return try {
            val response = api.getCharacters(
                page = page,
                name = filters.name.ifBlank { null },
                status = filters.status,
                gender = filters.gender
            )
            Either.Right(response.results.map { it.toDomain() })
        } catch (e: HttpException) {
            if (e.code() == 404) {
                Either.Right(emptyList())
            } else {
                Either.Left(Failure.fromThrowable(e))
            }
        } catch (e: Exception) {
            Either.Left(Failure.fromThrowable(e))
        }
    }

    override suspend fun getCharacterById(id: Int): Either<Failure, Character> {
        return safeApiCall {
            api.getCharacterById(id).toDomain()
        }
    }

    override suspend fun getEpisodesByIds(ids: String): Either<Failure, List<Episode>> {
        return safeApiCall {
            val episodeList = when (val response = api.getEpisodesByIds(ids)) {
                is List<*> -> {
                    response.map {
                        val json = Gson().toJson(it)
                        Gson().fromJson(json, EpisodeDto::class.java).toDomain()
                    }
                }
                else -> {
                    val json = Gson().toJson(response)
                    listOf(Gson().fromJson(json, EpisodeDto::class.java).toDomain())
                }
            }
            episodeList
        }
    }

    override suspend fun toggleFavorite(character: Character) {
        favoriteDao.toggleFavorite(CharacterEntity.fromDomain(character))
    }

    override fun getFavoriteIds(): Flow<List<Int>> {
        return favoriteDao.getFavoriteIds()
    }

    override fun getFavoriteCharacters(): Flow<List<Character>> {
        return favoriteDao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
