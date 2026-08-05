package com.jmanrique.testandrickmorty.ui.screens.list

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters

data class CharacterListState(
    val characters: List<Character> = emptyList(),
    val error: String? = null,
    val loading: LoadingState = LoadingState.Idle,
    val pagination: PaginationState = PaginationState(),
    val filterUi: FilterUiState = FilterUiState()
)

enum class LoadingState {
    Idle,
    Initial,
    Pagination
}

data class PaginationState(
    val page: Int = 1,
    val endReached: Boolean = false
)

data class FilterUiState(
    val filters: CharacterFilters = CharacterFilters(),
    val isSheetOpen: Boolean = false
)
