package com.jmanrique.testandrickmorty.data.repository

import com.jmanrique.testandrickmorty.data.local.dao.CharacterDao
import com.jmanrique.testandrickmorty.data.local.dao.EpisodeDao
import com.jmanrique.testandrickmorty.data.remote.RickMortyApi
import com.jmanrique.testandrickmorty.data.remote.dto.CharacterDto
import com.jmanrique.testandrickmorty.data.remote.dto.CharacterResponseDto
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterRepositoryTest {

    private val api: RickMortyApi = mockk()
    private val characterDao: CharacterDao = mockk(relaxed = true)
    private val episodeDao: EpisodeDao = mockk()
    private val repository = CharacterRepositoryImpl(api, characterDao, episodeDao)

    @Test
    fun `getCharacters should fetch from api and save to dao`() = runTest {
        // Given
        val filters = CharacterFilters()
        val responseDto = CharacterResponseDto(
            results = listOf(
                CharacterDto(1, "Rick", "Alive", "Human", "", "Male", mockk(relaxed = true), mockk(relaxed = true), "", emptyList())
            )
        )
        coEvery { api.getCharacters(any(), any(), any(), any()) } returns responseDto

        // When
        val result = repository.getCharacters(1, filters)

        // Then
        assertTrue(result.isRight)
        coVerify { characterDao.upsertCharacters(any()) }
    }
}
