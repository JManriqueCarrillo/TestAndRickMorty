package com.jmanrique.testandrickmorty.domain.usecase

import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetCharactersUseCaseTest {

    private val repository: CharacterRepository = mockk()
    @OptIn(ExperimentalCoroutinesApi::class)
    private val testDispatcher = UnconfinedTestDispatcher()
    private val useCase = GetCharactersUseCase(repository, testDispatcher)

    @Test
    fun `when execute is called, it should return success result from repository`() = runTest {
        // Given
        val expectedCharacters = listOf(
            Character(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "", emptyList())
        )
        val params = GetCharactersUseCase.Params(page = 1, filters = CharacterFilters())
        coEvery { repository.getCharacters(params.page, params.filters) } returns Either.Right(expectedCharacters)

        // When
        val result = useCase.execute(params)

        // Then
        assertTrue(result.isRight)
        result.fold({}, { characters ->
            assertEquals(expectedCharacters, characters)
        })
    }

    @Test
    fun `when repository returns failure, execute should return the same failure`() = runTest {
        // Given
        val expectedFailure = Failure.NetworkError("No connection")
        val params = GetCharactersUseCase.Params(page = 1, filters = CharacterFilters())
        coEvery { repository.getCharacters(params.page, params.filters) } returns Either.Left(expectedFailure)

        // When
        val result = useCase.execute(params)

        // Then
        assertTrue(result.isLeft)
        result.fold({ failure ->
            assertEquals(expectedFailure, failure)
        }, {})
    }
}
