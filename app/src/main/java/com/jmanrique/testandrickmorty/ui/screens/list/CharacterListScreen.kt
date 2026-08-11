package com.jmanrique.testandrickmorty.ui.screens.list

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jmanrique.testandrickmorty.ui.screens.list.components.CharacterItem
import com.jmanrique.testandrickmorty.ui.screens.list.components.CharacterItemShimmer
import com.jmanrique.testandrickmorty.ui.screens.list.components.FilterBottomSheet
import com.jmanrique.testandrickmorty.ui.screens.list.components.SyncStatusBar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun CharacterListScreen(
    viewModel: CharacterListViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onCharacterClick: (Int) -> Unit
) {
    val characters by viewModel.characters.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val filterUiState by viewModel.filterUiState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()

    val listState = rememberLazyListState()
    val favoriteListState = rememberLazyListState()
    val filterSheetState = rememberModalBottomSheetState()
    
    var isSearchActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val shouldLoadNextPage by remember {
        derivedStateOf {
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItemsCount = listState.layoutInfo.totalItemsCount
            lastVisibleItemIndex >= totalItemsCount - 3 && totalItemsCount > 0
        }
    }

    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(shouldLoadNextPage, syncState) {
        if (selectedTab == ListTab.All) {
            if (shouldLoadNextPage && !syncState.endReached && !syncState.isPaginating && syncState.error == null) {
                viewModel.loadNextPage()
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    if (isSearchActive) {
                        TextField(
                            value = filterUiState.filters.name,
                            onValueChange = viewModel::onSearchQueryChange,
                            placeholder = { Text("Search characters...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("search_field"),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            trailingIcon = {
                                IconButton(onClick = { 
                                    viewModel.onSearchQueryChange("")
                                    isSearchActive = false 
                                }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Close search")
                                }
                            }
                        )
                    } else {
                        Text(
                            text = "Characters",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                },
                actions = {
                    if (!isSearchActive) {
                        IconButton(
                            onClick = { isSearchActive = true },
                            modifier = Modifier.testTag("search_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                    IconButton(
                        onClick = { viewModel.onToggleFilterSheet(true) },
                        modifier = Modifier.testTag("filter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Filters",
                            tint = if (filterUiState.filters.status != null || filterUiState.filters.gender != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SyncStatusBar(
                isRefreshing = syncState.isRefreshing,
                syncError = syncState.error,
                hasData = characters.isNotEmpty()
            )

            PrimaryTabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                ListTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { viewModel.onTabSelected(tab) },
                        text = { Text(tab.name) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (syncState.isRefreshing && characters.isEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(6) {
                            CharacterItemShimmer()
                        }
                    }
                } 
                else if (syncState.error != null && characters.isEmpty() && !syncState.isPaginating) {
                    ErrorView(
                        message = syncState.error ?: "Unknown error",
                        onRetry = { viewModel.loadCharacters(reset = true) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else {
                    val currentScrollState = if (selectedTab == ListTab.All) listState else favoriteListState

                    if (characters.isEmpty()) {
                        val emptyMessage = if (selectedTab == ListTab.All) {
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
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("character_list"),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = characters,
                                key = { it.id }
                            ) { character ->
                                CharacterItem(
                                    character = character,
                                    isFavorite = favoriteIds.contains(character.id),
                                    onFavoriteToggle = { viewModel.onToggleFavorite(character) },
                                    onClick = { onCharacterClick(character.id) },
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                            }

                            if (syncState.isPaginating && selectedTab == ListTab.All) {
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

                            if (syncState.error != null && syncState.currentPage > 1 && selectedTab == ListTab.All) {
                                item {
                                    ErrorView(
                                        message = syncState.error ?: "Network error",
                                        onRetry = { viewModel.loadNextPage() },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                if (filterUiState.isSheetOpen) {
                    FilterBottomSheet(
                        filters = filterUiState.filters,
                        onFilterChange = viewModel::onFilterChange,
                        onDismiss = { viewModel.onToggleFilterSheet(false) },
                        sheetState = filterSheetState
                    )
                }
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
