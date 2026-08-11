package com.jmanrique.testandrickmorty.ui.screens.list

import com.jmanrique.testandrickmorty.domain.model.CharacterFilters

data class CharacterSyncState(
    val isRefreshing: Boolean = false,
    val isPaginating: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false,
    val currentPage: Int = 1
)

data class FilterUiState(
    val filters: CharacterFilters = CharacterFilters(),
    val isSheetOpen: Boolean = false
)

enum class ListTab {
    All, Favorites
}
