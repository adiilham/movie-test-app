package com.example.movietest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.movietest.presentation.details.MovieDetailScreen
import com.example.movietest.presentation.genres.GenresScreen
import com.example.movietest.presentation.home.HomeScreen
import com.example.movietest.presentation.movies.MovieListScreen
import com.example.movietest.ui.theme.MovieTestTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieTestTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            onMovieClick = { movieId ->
                                navController.navigate("movieDetail/$movieId")
                            },
                            onNavigateToList = { listType, listParam ->
                                navController.navigate("movieList/$listType/$listParam")
                            },
                            onNavigateToGenre = {
                                navController.navigate("genres")
                            }
                        )
                    }

                    composable("genres") {
                        GenresScreen(
                            onGenreClick = { genreId ->
                                navController.navigate("movieList/genre/$genreId")
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = "movieList/{listType}/{listParam}",
                        arguments = listOf(
                            navArgument("listType") { type = NavType.StringType },
                            navArgument("listParam") { type = NavType.StringType }
                        )
                    ) {
                        MovieListScreen(
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onMovieClick = { movieId ->
                                navController.navigate("movieDetail/$movieId")
                            }
                        )
                    }

                    composable(
                        route = "movieDetail/{movieId}",
                        arguments = listOf(
                            navArgument("movieId") {
                                type = NavType.IntType
                            }
                        )
                    ) {
                        MovieDetailScreen(
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
