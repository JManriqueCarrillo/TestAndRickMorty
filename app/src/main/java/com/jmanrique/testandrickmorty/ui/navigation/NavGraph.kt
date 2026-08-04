package com.jmanrique.testandrickmorty.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.material3.Text
import androidx.hilt.navigation.compose.hiltViewModel
import com.jmanrique.testandrickmorty.ui.screens.list.CharacterListScreen
import com.jmanrique.testandrickmorty.ui.screens.list.CharacterListViewModel
import kotlinx.serialization.Serializable

@Serializable
object CharacterListRoute

@Serializable
data class CharacterDetailRoute(val id: Int)

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = CharacterListRoute
    ) {
        composable<CharacterListRoute> {
            val viewModel: CharacterListViewModel = hiltViewModel()
            CharacterListScreen(
                viewModel = viewModel,
                onCharacterClick = { characterId ->
                    navController.navigate(CharacterDetailRoute(id = characterId))
                }
            )
        }
        composable<CharacterDetailRoute> {
            Text(text = "Character Detail Screen")
        }
    }
}
