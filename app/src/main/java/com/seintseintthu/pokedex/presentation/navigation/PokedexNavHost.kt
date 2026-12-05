package com.seintseintthu.pokedex.presentation.navigation

import android.net.Uri
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seintseintthu.pokedex.presentation.about.AboutScreen
import com.seintseintthu.pokedex.presentation.detail.DetailScreen
import com.seintseintthu.pokedex.presentation.home.HomeScreen
import com.seintseintthu.pokedex.presentation.settings.SettingsScreen

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PokedexNavHost() {
    val navController = rememberNavController()
    val animationDuration = 380

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = "home",
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(animationDuration, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(animationDuration))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth / 3 },
                    animationSpec = tween(animationDuration, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(animationDuration))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth / 3 },
                    animationSpec = tween(animationDuration, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(animationDuration))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(animationDuration, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(animationDuration))
            }
        ) {
            composable("home") {
                HomeScreen(
                    onPokemonClick = { pokemon ->
                        navController.navigate(
                            "detail/${pokemon.id}/${Uri.encode(pokemon.name)}/${Uri.encode(pokemon.imageUrl)}"
                        )
                    },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToAbout = { navController.navigate("about") },
                    animatedVisibilityScope = this@composable,
                    sharedTransitionScope = this@SharedTransitionLayout
                )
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
                    onBack = { navController.popBackStack() },
                    animatedVisibilityScope = this@composable,
                    sharedTransitionScope = this@SharedTransitionLayout
                )
            }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToAbout = { navController.navigate("about") }
                )
            }
            composable("about") {
                AboutScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
