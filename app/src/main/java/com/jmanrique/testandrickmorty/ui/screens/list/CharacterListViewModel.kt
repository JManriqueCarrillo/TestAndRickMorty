package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.lifecycle.viewModelScope
import com.jmanrique.testandrickmorty.core.architecture.BaseViewModel
import com.jmanrique.testandrickmorty.core.architecture.UiState
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.usecase.GetCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.GetFavoriteCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.GetFavoriteIdsUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val getFavoriteIdsUseCase: GetFavoriteIdsUseCase,
    private val getFavoriteCharactersUseCase: GetFavoriteCharactersUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : BaseViewModel() {

    private val _state = MutableStateFlow<UiState<CharacterListState>>(UiState.Loading)
    val state = _state.asStateFlow()

    private val loadMutex = Mutex()
    private val _searchFlow = MutableStateFlow("")
    private val _filterFlow = MutableStateFlow(CharacterFilters())

    private var currentFavoriteIds: Set<Int> = emptySet()
    private var currentFavoriteCharacters: List<Character> = emptyList()

    init {
        observeSearch()
        observeFavorites()
        loadCharacters(reset = true)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeFavorites() {
        getFavoriteIdsUseCase()
            .onEach { ids ->
                currentFavoriteIds = ids.toSet()
                _state.updateSuccess { it.copy(favoriteIds = currentFavoriteIds) }
            }
            .launchIn(viewModelScope)

        combine(_filterFlow, _searchFlow) { filters, search ->
            filters.copy(name = search)
        }.flatMapLatest { filters ->
            getFavoriteCharactersUseCase(filters)
        }.onEach { characters ->
            currentFavoriteCharacters = characters
            _state.updateSuccess { it.copy(favoriteCharacters = currentFavoriteCharacters) }
        }.launchIn(viewModelScope)
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        _searchFlow
            .debounce(500.milliseconds)
            .distinctUntilChanged()
            .onEach { query ->
                _state.updateSuccess {
                    it.copy(
                        filterUi = it.filterUi.copy(
                            filters = it.filterUi.filters.copy(name = query)
                        )
                    )
                }
                loadCharacters(reset = true)
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _searchFlow.value = query
        _state.updateSuccess {
            it.copy(
                filterUi = it.filterUi.copy(
                    filters = it.filterUi.filters.copy(name = query)
                )
            )
        }
    }

    fun onToggleFilterSheet(isOpen: Boolean) {
        _state.updateSuccess { it.copy(filterUi = it.filterUi.copy(isSheetOpen = isOpen)) }
    }

    fun onFilterChange(filters: CharacterFilters) {
        _filterFlow.value = filters
        _state.updateSuccess { it.copy(filterUi = it.filterUi.copy(filters = filters)) }
        loadCharacters(reset = true)
    }

    fun onTabSelected(tab: ListTab) {
        _state.updateSuccess { it.copy(selectedTab = tab) }
    }

    fun onToggleFavorite(character: Character) {
        viewModelScope.launch {
            toggleFavoriteUseCase(character)
        }
    }

    fun loadCharacters(reset: Boolean = false) {
        viewModelScope.launch {
            loadMutex.withLock {
                val currentState = _state.value.getOrNull() ?: CharacterListState(
                    favoriteIds = currentFavoriteIds,
                    favoriteCharacters = currentFavoriteCharacters
                )

                if (!reset && (currentState.isPaginating || currentState.pagination.endReached)) return@withLock

                val currentPage = if (reset) 1 else currentState.pagination.page

                if (!reset) {
                    _state.updateSuccess { it.copy(isPaginating = true, paginationError = null) }
                }

                val resultFlow = MutableStateFlow<UiState<List<Character>>>(UiState.Idle)
                
                executeUseCase(
                    targetStateFlow = resultFlow,
                    useCaseCall = {
                        getCharactersUseCase(
                            GetCharactersUseCase.Params(
                                page = currentPage,
                                filters = currentState.filterUi.filters
                            )
                        )
                    },
                    loadingState = if (reset) UiState.Loading else null,
                    onSuccess = { characters ->
                        _state.value = UiState.Success(
                            currentState.copy(
                                characters = if (reset) characters else currentState.characters + characters,
                                favoriteIds = currentFavoriteIds,
                                favoriteCharacters = currentFavoriteCharacters,
                                pagination = currentState.pagination.copy(
                                    page = if (reset) 2 else currentState.pagination.page + 1,
                                    endReached = characters.isEmpty()
                                ),
                                isPaginating = false,
                                paginationError = null
                            )
                        )
                    },
                    onError = { failure ->
                        if (reset) {
                            _state.value = UiState.Error(
                                message = failure.getErrorMessage(),
                                throwable = failure.getAssociatedThrowable()
                            )
                        } else {
                            _state.updateSuccess {
                                it.copy(
                                    isPaginating = false,
                                    paginationError = failure.getErrorMessage()
                                )
                            }
                        }
                    }
                )
                
                if (reset) {
                    _state.value = UiState.Loading
                }
            }
        }
    }

    fun loadNextPage() {
        loadCharacters(reset = false)
    }
}
