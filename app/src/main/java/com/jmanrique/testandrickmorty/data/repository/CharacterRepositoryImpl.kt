package com.jmanrique.testandrickmorty.data.repository

import android.util.Log
import com.google.gson.Gson
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.data.local.dao.EpisodeDao
import com.jmanrique.testandrickmorty.data.local.dao.CharacterDao
import com.jmanrique.testandrickmorty.data.local.entity.CharacterEntity
import com.jmanrique.testandrickmorty.data.local.entity.EpisodeEntity
import com.jmanrique.testandrickmorty.data.remote.RickMortyApi
import com.jmanrique.testandrickmorty.data.remote.dto.EpisodeDto
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.model.Episode
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import com.jmanrique.testandrickmorty.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import retrofit2.HttpException
import java.io.IOException

class CharacterRepositoryImpl @Inject constructor(
    private val api: RickMortyApi,
    private val characterDao: CharacterDao,
    private val episodeDao: EpisodeDao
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
            
            val domainCharacters = response.results.map { it.toDomain() }
            characterDao.upsertCharacters(domainCharacters.map { 
                CharacterEntity.fromDomain(it, page = page) 
            })
            
            Either.Right(domainCharacters)
        } catch (e: IOException) {
            Log.e("CharacterRepository", "Network Error during getCharacters", e)
            Either.Left(Failure.NetworkError("Network error: Please check your connection", e))
        } catch (e: HttpException) {
            if (e.code() == 404) {
                Either.Right(emptyList())
            } else {
                Either.Left(Failure.fromThrowable(e))
            }
        } catch (e: Exception) {
            Log.e("CharacterRepository", "Unexpected Error during getCharacters", e)
            Either.Left(Failure.fromThrowable(e))
        }
    }

    override suspend fun getCharacterById(id: Int): Either<Failure, Character> {
        return try {
            val remoteCharacter = api.getCharacterById(id).toDomain()
            characterDao.upsertCharacters(listOf(CharacterEntity.fromDomain(remoteCharacter)))
            Either.Right(remoteCharacter)
        } catch (e: Exception) {
            val cachedCharacter = characterDao.getCharacterById(id)?.toDomain()
            if (cachedCharacter != null) {
                Either.Right(cachedCharacter)
            } else {
                Either.Left(Failure.fromThrowable(e))
            }
        }
    }

    override suspend fun getEpisodesByIds(ids: String): Either<Failure, List<Episode>> {
        return try {
            val response = api.getEpisodesByIds(ids)
            val episodeList = when (response) {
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
            episodeDao.insertEpisodes(episodeList.map { EpisodeEntity.fromDomain(it) })
            Either.Right(episodeList)
        } catch (e: Exception) {
            val idList = ids.split(",").mapNotNull { it.toIntOrNull() }
            val cachedEpisodes = episodeDao.getEpisodesByIds(idList).map { it.toDomain() }
            
            if (cachedEpisodes.isNotEmpty()) {
                Either.Right(cachedEpisodes)
            } else {
                Either.Left(Failure.fromThrowable(e))
            }
        }
    }

    override fun observeCharacters(filters: CharacterFilters): Flow<List<Character>> {
        return characterDao.getCharactersFiltered(
            name = filters.name.ifBlank { null },
            status = filters.status,
            gender = filters.gender
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(character: Character) {
        characterDao.toggleFavorite(CharacterEntity.fromDomain(character))
    }

    override fun getFavoriteIds(): Flow<List<Int>> {
        return characterDao.getFavoriteIds()
    }

    override fun getFavoriteCharacters(): Flow<List<Character>> {
        return characterDao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
