package com.jmanrique.testandrickmorty.ui.screens.list

import app.cash.turbine.test
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.connectivity.NetworkMonitor
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.usecase.GetCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.ObserveCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.GetFavoriteCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.GetFavoriteIdsUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.ToggleFavoriteUseCase
import com.jmanrique.testandrickmorty.rules.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CharacterListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getCharactersUseCase: GetCharactersUseCase = mockk()
    private val observeCharactersUseCase: ObserveCharactersUseCase = mockk()
    private val getFavoriteIdsUseCase: GetFavoriteIdsUseCase = mockk()
    private val getFavoriteCharactersUseCase: GetFavoriteCharactersUseCase = mockk()
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase = mockk()
    private val networkMonitor: NetworkMonitor = mockk()

    private fun createViewModel(): CharacterListViewModel {
        return CharacterListViewModel(
            getCharactersUseCase,
            observeCharactersUseCase,
            getFavoriteIdsUseCase,
            getFavoriteCharactersUseCase,
            toggleFavoriteUseCase,
            networkMonitor
        )
    }

    @Test
    fun `initial state should be idle and then load characters`() = runTest {
        // Given
        every { networkMonitor.isOnline } returns flowOf(true)
        every { observeCharactersUseCase(any()) } returns flowOf(emptyList())
        every { getFavoriteCharactersUseCase(any()) } returns flowOf(emptyList())
        every { getFavoriteIdsUseCase() } returns flowOf(emptyList())
        coEvery { getCharactersUseCase(any()) } returns Either.Right(emptyList())

        // When
        val viewModel = createViewModel()

        // Then
        viewModel.syncState.test {
            val state = awaitItem()
            assertEquals(2, state.currentPage)
            assertFalse(state.isRefreshing)
        }
    }

    @Test
    fun `when search query changes, characters should be updated`() = runTest {
        // Given
        val query = "Rick"
        val expectedCharacters = listOf(
            Character(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "", emptyList())
        )
        every { networkMonitor.isOnline } returns flowOf(true)
        every { observeCharactersUseCase(any()) } returns flowOf(expectedCharacters)
        every { getFavoriteCharactersUseCase(any()) } returns flowOf(emptyList())
        every { getFavoriteIdsUseCase() } returns flowOf(emptyList())
        coEvery { getCharactersUseCase(any()) } returns Either.Right(expectedCharacters)

        val viewModel = createViewModel()

        // When
        viewModel.onSearchQueryChange(query)

        // Then
        viewModel.characters.test {
            val items = awaitItem()
            assertEquals(expectedCharacters, items)
        }
    }

    @Test
    fun `given a list of characters, when status filter is applied, then the list results filtered`() = runTest {
        // Given
        val rick = Character(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "", emptyList())
        val morty = Character(2, "Morty", "Alive", "Human", "", "Male", "Earth", "Earth", "", emptyList())
        val summer = Character(3, "Summer", "Dead", "Human", "", "Female", "Earth", "Earth", "", emptyList())

        val allCharacters = listOf(rick, morty, summer)
        val aliveCharacters = listOf(rick, morty)
        val deadCharacters = listOf(summer)

        every { observeCharactersUseCase(match { it.status == null }) } returns flowOf(allCharacters)
        every { observeCharactersUseCase(match { it.status == "Alive" }) } returns flowOf(aliveCharacters)
        every { observeCharactersUseCase(match { it.status == "Dead" }) } returns flowOf(deadCharacters)

        every { networkMonitor.isOnline } returns flowOf(true)
        every { getFavoriteIdsUseCase() } returns flowOf(emptyList())
        every { getFavoriteCharactersUseCase(any()) } returns flowOf(emptyList())
        coEvery { getCharactersUseCase(any()) } returns Either.Right(emptyList())

        val viewModel = createViewModel()

        viewModel.characters.test {
            assertEquals(allCharacters, awaitItem())

            // When
            viewModel.onFilterChange(CharacterFilters(status = "Alive"))
            // Then
            assertEquals(aliveCharacters, awaitItem())

            // When
            viewModel.onFilterChange(CharacterFilters(status = "Dead"))
            // Then
            assertEquals(deadCharacters, awaitItem())
        }
    }
}
