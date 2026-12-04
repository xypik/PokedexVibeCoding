package com.seintseintthu.pokedex.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seintseintthu.pokedex.presentation.detail.DetailScreen
import com.seintseintthu.pokedex.presentation.home.HomeScreen

@Composable
fun PokedexNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(onPokemonClick = { pokemon ->
                navController.navigate(
                    "detail/${pokemon.id}/${Uri.encode(pokemon.name)}/${Uri.encode(pokemon.imageUrl)}"
                )
            })
        }
        composable(
            route = "detail/{id}/{name}/{imageUrl}",
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("name") { type = NavType.StringType },
                navArgument("imageUrl") { type = NavType.StringType }
            )
        ) { entry ->
            DetailScreen(
                id = entry.arguments?.getInt("id") ?: 1,
                name = Uri.decode(entry.arguments?.getString("name").orEmpty()),
                imageUrl = Uri.decode(entry.arguments?.getString("imageUrl").orEmpty()),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
