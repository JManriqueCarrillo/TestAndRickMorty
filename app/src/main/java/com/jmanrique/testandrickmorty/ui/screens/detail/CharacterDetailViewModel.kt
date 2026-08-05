package com.jmanrique.testandrickmorty.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.jmanrique.testandrickmorty.core.architecture.BaseViewModel
import com.jmanrique.testandrickmorty.core.architecture.Either
import com.jmanrique.testandrickmorty.core.architecture.Failure
import com.jmanrique.testandrickmorty.core.architecture.UiState
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.Episode
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import com.jmanrique.testandrickmorty.domain.usecase.GetCharacterDetailUseCase
import com.jmanrique.testandrickmorty.ui.navigation.CharacterDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase,
    private val repository: CharacterRepository,
    savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    private val characterId: Int = savedStateHandle.toRoute<CharacterDetailRoute>().id

    private val _characterDetail = MutableStateFlow<UiState<Character>>(UiState.Idle)
    private val _episodesDetail = MutableStateFlow<UiState<List<Episode>>>(UiState.Idle)

    val state: StateFlow<CharacterDetailState> = combine(
        _characterDetail,
        _episodesDetail
    ) { character, episodes ->
        CharacterDetailState(
            characterDetail = character,
            episodesDetail = episodes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CharacterDetailState()
    )

    init {
        loadCharacter()
    }

    fun loadCharacter() {
        executeUseCase(
            targetStateFlow = _characterDetail,
            useCaseCall = { getCharacterDetailUseCase(characterId) },
            onSuccess = { character ->
                loadEpisodes(character.episodes)
            }
        )
    }

    private fun loadEpisodes(episodeUrls: List<String>) {
        if (episodeUrls.isEmpty()) {
            _episodesDetail.value = UiState.Success(emptyList())
            return
        }

        val ids = episodeUrls.joinToString(",") { it.split("/").last() }
        executeUseCase(
            targetStateFlow = _episodesDetail,
            useCaseCall = { repository.getEpisodesByIds(ids) }
        )
    }
}
