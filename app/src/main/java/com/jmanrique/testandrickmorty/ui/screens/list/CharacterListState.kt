package com.jmanrique.testandrickmorty.ui.screens.list

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters

data class CharacterListState(
    val characters: List<Character> = emptyList(),
    val pagination: PaginationState = PaginationState(),
    val filterUi: FilterUiState = FilterUiState(),
    val isPaginating: Boolean = false,
    val paginationError: String? = null
)

data class PaginationState(
    val page: Int = 1,
    val endReached: Boolean = false
)

data class FilterUiState(
    val filters: CharacterFilters = CharacterFilters(),
    val isSheetOpen: Boolean = false
)
