package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.lifecycle.viewModelScope
import com.jmanrique.testandrickmorty.core.architecture.BaseViewModel
import com.jmanrique.testandrickmorty.core.architecture.UiState
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.usecase.GetCharactersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase
) : BaseViewModel() {

    private val _state = MutableStateFlow<UiState<CharacterListState>>(UiState.Loading)
    val state = _state.asStateFlow()

    private val loadMutex = Mutex()
    private val _searchFlow = MutableStateFlow("")

    init {
        observeSearch()
        loadCharacters(reset = true)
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
        _state.updateSuccess { it.copy(filterUi = it.filterUi.copy(filters = filters)) }
        loadCharacters(reset = true)
    }

    fun loadCharacters(reset: Boolean = false) {
        viewModelScope.launch {
            loadMutex.withLock {
                val currentState = _state.value.getOrNull() ?: CharacterListState()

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
