package com.jmanrique.testandrickmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.jmanrique.testandrickmorty.ui.navigation.NavGraph
import com.jmanrique.testandrickmorty.ui.theme.TestAndRickMortyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestAndRickMortyTheme {
                val navController = rememberNavController()
                NavContent(
                    navController = navController,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun NavContent(
    navController: androidx.navigation.NavHostController,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        NavGraph(navController = navController)
    }
}
