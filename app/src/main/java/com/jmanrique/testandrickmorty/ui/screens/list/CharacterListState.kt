package com.jmanrique.testandrickmorty.ui.screens.list

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters

data class CharacterListState(
    val characters: List<Character> = emptyList(),
    val favoriteCharacters: List<Character> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val pagination: PaginationState = PaginationState(),
    val filterUi: FilterUiState = FilterUiState(),
    val isPaginating: Boolean = false,
    val paginationError: String? = null,
    val selectedTab: ListTab = ListTab.All
)

enum class ListTab {
    All, Favorites
}

data class PaginationState(
    val page: Int = 1,
    val endReached: Boolean = false
)

data class FilterUiState(
    val filters: CharacterFilters = CharacterFilters(),
    val isSheetOpen: Boolean = false
)
