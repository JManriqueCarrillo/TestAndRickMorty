package com.jmanrique.testandrickmorty.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.jmanrique.testandrickmorty.ui.screens.detail.CharacterDetailScreen
import com.jmanrique.testandrickmorty.ui.screens.detail.CharacterDetailViewModel
import com.jmanrique.testandrickmorty.ui.screens.list.CharacterListScreen
import com.jmanrique.testandrickmorty.ui.screens.list.CharacterListViewModel
import kotlinx.serialization.Serializable

@Serializable
object CharacterListRoute

@Serializable
data class CharacterDetailRoute(val id: Int)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NavGraph(navController: NavHostController) {
    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = CharacterListRoute
        ) {
            composable<CharacterListRoute> {
                val viewModel: CharacterListViewModel = hiltViewModel()
                CharacterListScreen(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onCharacterClick = { characterId ->
                        navController.navigate(CharacterDetailRoute(id = characterId))
                    }
                )
            }
            composable<CharacterDetailRoute> {
                val viewModel: CharacterDetailViewModel = hiltViewModel()
                CharacterDetailScreen(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
