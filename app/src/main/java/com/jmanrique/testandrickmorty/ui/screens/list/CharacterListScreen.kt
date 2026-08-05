package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jmanrique.testandrickmorty.core.architecture.UiState
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.ui.screens.list.components.CharacterItem
import com.jmanrique.testandrickmorty.ui.screens.list.components.CharacterItemShimmer
import com.jmanrique.testandrickmorty.ui.screens.list.components.FilterBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    viewModel: CharacterListViewModel,
    onCharacterClick: (Int) -> Unit
) {
    val uiState by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    val favoriteListState = rememberLazyListState()
    val filterSheetState = rememberModalBottomSheetState()
    
    val currentFilters = when (val s = uiState) {
        is UiState.Success -> s.data.filterUi.filters
        else -> CharacterFilters()
    }

    val shouldLoadNextPage by remember {
        derivedStateOf {
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItemsCount = listState.layoutInfo.totalItemsCount
            lastVisibleItemIndex >= totalItemsCount - 3 && totalItemsCount > 0
        }
    }

    LaunchedEffect(shouldLoadNextPage) {
        val state = uiState
        if (state is UiState.Success && state.data.selectedTab == ListTab.All) {
            if (shouldLoadNextPage && !state.data.pagination.endReached && !state.data.isPaginating) {
                viewModel.loadNextPage()
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                SearchBar(
                    query = currentFilters.name,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onSearch = { },
                    active = false,
                    onActiveChange = { },
                    placeholder = { Text("Search characters...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (currentFilters.name.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.onToggleFilterSheet(true) }) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Filters",
                                    tint = if (currentFilters.status != null || currentFilters.gender != null) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) { }

                if (uiState is UiState.Success) {
                    val data = (uiState as UiState.Success<CharacterListState>).data
                    PrimaryTabRow(
                        selectedTabIndex = data.selectedTab.ordinal,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        ListTab.entries.forEach { tab ->
                            Tab(
                                selected = data.selectedTab == tab,
                                onClick = { viewModel.onTabSelected(tab) },
                                text = { Text(tab.name) }
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(6) {
                            CharacterItemShimmer()
                        }
                    }
                }
                is UiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.loadCharacters(reset = true) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is UiState.Success -> {
                    val data = state.data
                    val currentList = if (data.selectedTab == ListTab.All) data.characters else data.favoriteCharacters
                    val currentScrollState = if (data.selectedTab == ListTab.All) listState else favoriteListState

                    if (currentList.isEmpty() && !data.isPaginating) {
                        val emptyMessage = if (data.selectedTab == ListTab.All) {
                            "No characters found matching your criteria"
                        } else {
                            "You haven't added any favorites yet"
                        }
                        Text(
                            text = emptyMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp)
                        )
                    } else {
                        LazyColumn(
                            state = currentScrollState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = currentList,
                                key = { it.id }
                            ) { character ->
                                CharacterItem(
                                    character = character,
                                    isFavorite = data.favoriteIds.contains(character.id),
                                    onFavoriteToggle = { viewModel.onToggleFavorite(character) },
                                    onClick = { onCharacterClick(character.id) }
                                )
                            }

                            if (data.isPaginating && data.selectedTab == ListTab.All) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }

                            if (data.paginationError != null && data.selectedTab == ListTab.All) {
                                item {
                                    ErrorView(
                                        message = data.paginationError,
                                        onRetry = { viewModel.loadNextPage() },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    if (data.filterUi.isSheetOpen) {
                        FilterBottomSheet(
                            filters = data.filterUi.filters,
                            onFilterChange = viewModel::onFilterChange,
                            onDismiss = { viewModel.onToggleFilterSheet(false) },
                            sheetState = filterSheetState
                        )
                    }
                }
                UiState.Idle -> { /* Do nothing */ }
            }
        }
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
