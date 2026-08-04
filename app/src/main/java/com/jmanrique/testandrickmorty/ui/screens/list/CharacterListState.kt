package com.jmanrique.testandrickmorty.ui.screens.list

import com.jmanrique.testandrickmorty.domain.model.Character

data class CharacterListState(
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val error: String? = null
)
