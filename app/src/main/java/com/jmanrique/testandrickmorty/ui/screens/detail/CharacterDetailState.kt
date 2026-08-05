package com.jmanrique.testandrickmorty.ui.screens.detail

import com.jmanrique.testandrickmorty.core.architecture.UiState
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.Episode

data class CharacterDetailState(
    val characterDetail: UiState<Character> = UiState.Idle,
    val episodesDetail: UiState<List<Episode>> = UiState.Idle,
    val isFavorite: Boolean = false
)
