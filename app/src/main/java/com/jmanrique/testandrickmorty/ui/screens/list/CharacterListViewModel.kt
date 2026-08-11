package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.lifecycle.viewModelScope
import com.jmanrique.testandrickmorty.core.architecture.BaseViewModel
import com.jmanrique.testandrickmorty.core.architecture.UiState
import com.jmanrique.testandrickmorty.core.connectivity.NetworkMonitor
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.usecase.GetCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.ObserveCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.GetFavoriteCharactersUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.GetFavoriteIdsUseCase
import com.jmanrique.testandrickmorty.domain.usecase.favorites.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val observeCharactersUseCase: ObserveCharactersUseCase,
    private val getFavoriteIdsUseCase: GetFavoriteIdsUseCase,
    private val getFavoriteCharactersUseCase: GetFavoriteCharactersUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val networkMonitor: NetworkMonitor
) : BaseViewModel() {

    private val loadMutex = Mutex()
    private val _searchFlow = MutableStateFlow("")
    private val _filterFlow = MutableStateFlow(CharacterFilters())
    private val _isSheetOpen = MutableStateFlow(false)
    private val _selectedTab = MutableStateFlow(ListTab.All)
    private var currentPage = 1
    private var endReached = false
    private val _syncStatus = MutableStateFlow<UiState<List<Character>>>(UiState.Idle)

    val syncState: StateFlow<CharacterSyncState> = combine(
        _syncStatus,
        networkMonitor.isOnline
    ) { status, isOnline ->
        CharacterSyncState(
            isRefreshing = status is UiState.Loading && currentPage == 1,
            isPaginating = status is UiState.Loading && currentPage > 1,
            error = if (!isOnline) "No internet connection" else (status as? UiState.Error)?.message,
            endReached = endReached,
            currentPage = currentPage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CharacterSyncState())

    val filterUiState: StateFlow<FilterUiState> = combine(
        _filterFlow,
        _searchFlow,
        _isSheetOpen
    ) { filters, search, isOpen ->
        FilterUiState(filters = filters.copy(name = search), isSheetOpen = isOpen)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FilterUiState())

    @OptIn(ExperimentalCoroutinesApi::class)
    val characters: StateFlow<List<Character>> = combine(
        _filterFlow,
        _searchFlow,
        _selectedTab
    ) { filters, search, tab ->
        Triple(filters.copy(name = search), search, tab)
    }.distinctUntilChanged().flatMapLatest { (filters, _, tab) ->
        if (tab == ListTab.Favorites) {
            getFavoriteCharactersUseCase(filters)
        } else {
            observeCharactersUseCase(filters)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<Int>> = getFavoriteIdsUseCase()
        .distinctUntilChanged()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val selectedTab: StateFlow<ListTab> = _selectedTab

    init {
        loadCharacters(reset = true)
        observeNetworkRecovery()
    }

    private fun observeNetworkRecovery() {
        viewModelScope.launch {
            networkMonitor.isOnline
                .distinctUntilChanged()
                .filter { it }
                .collectLatest {
                    val status = _syncStatus.value
                    if (status is UiState.Error) {
                        loadCharacters(reset = currentPage == 1)
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchFlow.value = query
    }

    fun onToggleFilterSheet(isOpen: Boolean) {
        _isSheetOpen.value = isOpen
    }

    fun onFilterChange(filters: CharacterFilters) {
        _filterFlow.value = filters
        loadCharacters(reset = true)
    }

    fun onTabSelected(tab: ListTab) {
        _selectedTab.value = tab
    }

    fun onToggleFavorite(character: Character) {
        viewModelScope.launch {
            toggleFavoriteUseCase(character)
        }
    }

    fun loadCharacters(reset: Boolean = false) {
        viewModelScope.launch {
            loadMutex.withLock {
                val status = _syncStatus.value
                if (!reset && (status is UiState.Loading || endReached)) return@withLock

                if (reset) {
                    currentPage = 1
                    endReached = false
                }

                val currentFilters = _filterFlow.value.copy(name = _searchFlow.value)

                executeUseCase(
                    targetStateFlow = _syncStatus,
                    useCaseCall = { 
                        getCharactersUseCase(GetCharactersUseCase.Params(page = currentPage, filters = currentFilters)) 
                    },
                    onSuccess = { newCharacters ->
                        currentPage++
                        endReached = newCharacters.isEmpty()
                    }
                )
            }
        }
    }

    fun loadNextPage() {
        loadCharacters(reset = false)
    }
}
