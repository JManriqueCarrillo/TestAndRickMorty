package com.jmanrique.testandrickmorty.ui.screens.list

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters

data class CharacterListState(
    val isLoading: Boolean = false,
    val isPaginationLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val error: String? = null,
    val page: Int = 1,
    val endReached: Boolean = false,
    val filters: CharacterFilters = CharacterFilters(),
    val isFilterSheetOpen: Boolean = false
)
