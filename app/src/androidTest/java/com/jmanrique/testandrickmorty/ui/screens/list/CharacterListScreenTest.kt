package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.jmanrique.testandrickmorty.MainActivity
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.di.RepositoryModule
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
@UninstallModules(RepositoryModule::class)
class CharacterListScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @BindValue
    @JvmField
    val repository: CharacterRepository = mockk(relaxed = true)

    private val fakeCharacters = listOf(
        Character(1, "Rick Sanchez", "Alive", "Human", "", "Male", "Earth", "Earth", "", emptyList()),
        Character(2, "Morty Smith", "Alive", "Human", "", "Male", "Earth", "Earth", "", emptyList()),
        Character(3, "Summer Smith", "Dead", "Human", "", "Female", "Earth", "Earth", "", emptyList())
    )

    private val charactersFlow = MutableStateFlow(fakeCharacters)

    @Before
    fun init() {
        every { repository.observeCharacters(any()) } returns charactersFlow
        every { repository.getFavoriteIds() } returns flowOf(emptyList())
        every { repository.getFavoriteCharacters() } returns flowOf(emptyList())
        coEvery { repository.getCharacters(any(), any()) } returns Either.Right(fakeCharacters)
        
        hiltRule.inject()
    }

    @Test
    fun character_list_should_be_present_and_show_data() {
        composeTestRule.waitUntil(10000) {
            composeTestRule.onAllNodes(hasTestTag("character_list")).fetchSemanticsNodes().isNotEmpty()
        }
        
        composeTestRule.onNodeWithText("Rick Sanchez", ignoreCase = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Summer Smith", ignoreCase = true).assertIsDisplayed()
    }

    @Test
    fun clicking_search_opens_search_field() {
        composeTestRule.onNodeWithTag("search_button").performClick()
        composeTestRule.onNodeWithTag("search_field").assertIsDisplayed()
    }

    @Test
    fun clicking_filters_opens_bottom_sheet() {
        composeTestRule.onNodeWithTag("filter_button").performClick()
        composeTestRule.onNodeWithTag("filter_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("FILTERS", ignoreCase = true).assertIsDisplayed()
    }

    @Test
    fun filtering_by_status_dead_updates_list() {
        composeTestRule.waitUntil(10000) {
            composeTestRule.onAllNodes(hasTestTag("character_list")).fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("Rick Sanchez", ignoreCase = true).assertIsDisplayed()

        composeTestRule.onNodeWithTag("filter_button").performClick()
        composeTestRule.onNodeWithText("Dead", ignoreCase = true).performClick()
        
        charactersFlow.value = fakeCharacters.filter { it.status == "Dead" }

        composeTestRule.onNodeWithText("Rick Sanchez", ignoreCase = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("Summer Smith", ignoreCase = true).assertIsDisplayed()
    }
}
