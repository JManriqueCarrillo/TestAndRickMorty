package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState())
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
            .debounce(500L)
            .distinctUntilChanged()
            .onEach { query ->
                _state.update { it.copy(filterUi = it.filterUi.copy(filters = it.filterUi.filters.copy(name = query))) }
                loadCharacters(reset = true)
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _searchFlow.value = query
        _state.update { it.copy(filterUi = it.filterUi.copy(filters = it.filterUi.filters.copy(name = query))) }
    }

    fun onToggleFilterSheet(isOpen: Boolean) {
        _state.update { it.copy(filterUi = it.filterUi.copy(isSheetOpen = isOpen)) }
    }

    fun onFilterChange(filters: CharacterFilters) {
        _state.update { it.copy(filterUi = it.filterUi.copy(filters = filters)) }
        loadCharacters(reset = true)
    }

    fun loadCharacters(reset: Boolean = false) {
        viewModelScope.launch {
            loadMutex.withLock {
                if (!reset && (_state.value.loading != LoadingState.Idle || _state.value.pagination.endReached)) return@withLock

                val currentPage = if (reset) 1 else _state.value.pagination.page

                if (reset) {
                    _state.update { it.copy(
                        loading = LoadingState.Initial,
                        error = null,
                        characters = emptyList(),
                        pagination = it.pagination.copy(page = 1, endReached = false)
                    ) }
                } else {
                    _state.update { it.copy(loading = LoadingState.Pagination, error = null) }
                }
                
                getCharactersUseCase(
                    page = currentPage,
                    filters = _state.value.filterUi.filters
                )
                    .onSuccess { characters ->
                        _state.update { it.copy(
                            loading = LoadingState.Idle,
                            characters = if (reset) characters else it.characters + characters,
                            pagination = it.pagination.copy(
                                page = if (reset) 2 else it.pagination.page + 1,
                                endReached = characters.isEmpty()
                            )
                        ) }
                    }
                    .onFailure { error ->
                        _state.update { it.copy(
                            loading = LoadingState.Idle,
                            error = error.message ?: "An unexpected error occurred"
                        ) }
                    }
            }
        }
    }

    fun loadNextPage() {
        loadCharacters(reset = false)
    }
}
