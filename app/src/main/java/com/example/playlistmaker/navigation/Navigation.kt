package com.example.playlistmaker.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.ui.favorite.FavoritesViewModel
import com.example.playlistmaker.ui.favorite.FavoritesViewModelFactory
import com.example.playlistmaker.ui.playlist.PlaylistsViewModel
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.ui.search.SearchViewModelFactory
import com.example.playlistmaker.ui.trackdetail.TrackDetailsViewModel
import com.example.playlistmaker.ui.trackdetail.TrackDetailsViewModelFactory
import com.example.playlistmaker.ui.favorite.FavoriteTracksScreen
import com.example.playlistmaker.ui.main.MainScreen
import com.example.playlistmaker.ui.playlist.CreatePlaylistScreen
import com.example.playlistmaker.ui.playlist.PlaylistDetailsScreen
import com.example.playlistmaker.ui.playlist.PlaylistsScreen
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.settings.SettingsScreen
import com.example.playlistmaker.ui.trackdetails.TrackDetailsScreen
import com.google.gson.Gson

enum class Screen {
    MAIN_SCREEN,
    SEARCH_SCREEN,
    SETTINGS_SCREEN,
    MEDIA_LIBRARY_SCREEN,
    SINGLE_PLAYLIST_SCREEN,
    CREATE_PLAYLIST_SCREEN,
    TRACK_DETAILS_SCREEN,
    FAVORITES_SCREEN
}

fun NavController.safePopBackStack() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        popBackStack()
    }
}
private const val TRANSITION_DURATION = 200
class PlaylistHost(
    private val navController: NavController,
    private val playlistsViewModel: PlaylistsViewModel
) {

    private fun navigateToSearch() {
        navController.navigate(Screen.SEARCH_SCREEN.name)
    }

    private fun navigateToSettings() {
        navController.navigate(Screen.SETTINGS_SCREEN.name)
    }

    private fun navigateToMediaLibrary() {
        navController.navigate(Screen.MEDIA_LIBRARY_SCREEN.name)
    }

    private fun navigateToPlaylist(playlistId: Long) {
        navController.navigate("${Screen.SINGLE_PLAYLIST_SCREEN.name}/$playlistId")
    }
    private fun navigateToCreatePlaylist() {
        navController.navigate(Screen.CREATE_PLAYLIST_SCREEN.name)
    }
    private fun navigateToFavorites() {
        navController.navigate(Screen.FAVORITES_SCREEN.name)
    }


    @Composable
    fun PlaylistNavHost() {
        val navHostController = navController as NavHostController
        val gson = Gson()

        NavHost(
            navController = navHostController,
            startDestination = Screen.MAIN_SCREEN.name,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(TRANSITION_DURATION)
                ) + fadeIn(animationSpec = tween(TRANSITION_DURATION))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(TRANSITION_DURATION)
                ) + fadeOut(animationSpec = tween(TRANSITION_DURATION))
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(TRANSITION_DURATION)
                ) + fadeIn(animationSpec = tween(TRANSITION_DURATION))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(TRANSITION_DURATION)
                ) + fadeOut(animationSpec = tween(TRANSITION_DURATION))
            }
        ) {
            composable(route = Screen.MAIN_SCREEN.name) {
                MainScreen(
                    onSearchClick = ::navigateToSearch,
                    onSettingsClick = ::navigateToSettings,
                    onMediaLibraryClick = ::navigateToMediaLibrary,
                    onFavoritesClick = ::navigateToFavorites
                )
            }
            composable(
                route = "${Screen.SINGLE_PLAYLIST_SCREEN.name}/{playlistId}",
                arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
            ) { backStackEntry ->
                val playlistId = backStackEntry.arguments?.getLong("playlistId")
                if (playlistId != null) {
                    PlaylistDetailsScreen(
                        playlistId = playlistId,
                        viewModel = playlistsViewModel,
                        onBackClick = { navHostController.safePopBackStack() },
                        onTrackClick = { track ->
                            val trackJson = Uri.encode(gson.toJson(track))
                            navHostController.navigate("${Screen.TRACK_DETAILS_SCREEN.name}/$trackJson")
                        }
                    )
                }
            }
            composable(route = Screen.FAVORITES_SCREEN.name) {
                val viewModel: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModelFactory()
                )
                FavoriteTracksScreen(
                    viewModel = viewModel,
                    onTrackClick = { track ->
                        val trackJson = Uri.encode(gson.toJson(track))
                        navHostController.navigate("${Screen.TRACK_DETAILS_SCREEN.name}/$trackJson")
                    },
                    onBackClick = { navHostController.safePopBackStack() }
                )
            }

            composable(route = Screen.SEARCH_SCREEN.name) {
                val searchViewModel: SearchViewModel = viewModel(
                    factory = SearchViewModelFactory()
                )
                SearchScreen(
                    navController = navHostController,
                    viewModel = searchViewModel,
                    onTrackClick = { track ->
                        val trackJson = Uri.encode(gson.toJson(track))
                        navHostController.navigate("${Screen.TRACK_DETAILS_SCREEN.name}/$trackJson")
                    },
                    onBackClick = { navHostController.safePopBackStack() }
                )
            }

            composable(route = Screen.SETTINGS_SCREEN.name) {
                SettingsScreen(
                    onBackClick = { navHostController.safePopBackStack() }
                )
            }
            composable(route = Screen.MEDIA_LIBRARY_SCREEN.name) {
                PlaylistsScreen(
                    modifier = Modifier.fillMaxSize(),
                    playlistsViewModel = playlistsViewModel,
                    addNewPlaylist = ::navigateToCreatePlaylist,
                    navigateToPlaylist = ::navigateToPlaylist,
                    navigateBack = { navHostController.safePopBackStack() }
                )
            }
            composable(route = Screen.CREATE_PLAYLIST_SCREEN.name) {
                CreatePlaylistScreen(
                    onBackClick = { navHostController.safePopBackStack() },
                    onCreateClick = { name, description, imageUri ->
                        playlistsViewModel.createNewPlayList(name, description, imageUri)
                        navHostController.safePopBackStack()
                    }
                )
            }
            composable(
                route = "${Screen.TRACK_DETAILS_SCREEN.name}/{track}",
                arguments = listOf(navArgument("track") { type = NavType.StringType })
            ) { backStackEntry ->
                val trackJson = backStackEntry.arguments?.getString("track")
                if (trackJson != null) {
                    val track = gson.fromJson(trackJson, Track::class.java)

                    val factory = TrackDetailsViewModelFactory(track = track)
                    val viewModel: TrackDetailsViewModel = viewModel(factory = factory)

                    TrackDetailsScreen(
                        viewModel = viewModel,
                        playlistsViewModel = playlistsViewModel,
                        onBackClick = { navHostController.safePopBackStack() }
                    )
                } else {
                    Text(stringResource(R.string.track_not_found))
                }
            }
        }
    }
}