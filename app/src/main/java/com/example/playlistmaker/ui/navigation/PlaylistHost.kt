package com.example.playlistmaker.ui.navigation
import com.example.playlistmaker.ui.playlists.PlaylistViewModel
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.playlistmaker.ui.activity.MainScreen
import com.example.playlistmaker.ui.activity.SettingsScreen
import com.example.playlistmaker.ui.favorites.FavoritesScreen
import com.example.playlistmaker.ui.playlists.PlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistsScreen
import com.example.playlistmaker.ui.playlists.NewPlaylistScreen
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.ui.trackdetails.TrackDetailsScreen
import com.example.playlistmaker.ui.playlists.NewPlaylistViewModel

@Composable
fun PlaylistHost(navController: NavHostController) {

    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.getViewModelFactory()
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {

        composable(Screen.Main.route) {
            MainScreen(
                openSearch = { navController.navigate(Screen.Search.route) },
                openPlaylists = { navController.navigate(Screen.Playlists.route) },
                openFavorites = { navController.navigate(Screen.Favorites.route) },
                openSettings = { navController.navigate(Screen.Settings.route) },
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                viewModel = searchViewModel,
                modifier = Modifier,
                onTrackClick = { trackId ->
                    navController.navigate(Screen.TrackDetails.createRoute(trackId))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Playlists.route) {
            PlaylistsScreen(
                onBackClick = { navController.popBackStack() },
                onCreatePlaylistClick = { navController.navigate(Screen.CreatePlaylist.route) },
                onPlaylistClick = { playlistId ->
                    navController.navigate(Screen.Playlist.createRoute(playlistId))
                }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onBackClick = { navController.popBackStack() },
                onTrackClick = { trackId ->
                    navController.navigate(Screen.TrackDetails.createRoute(trackId))
                }
            )
        }

        composable(Screen.CreatePlaylist.route) {
            val vm: NewPlaylistViewModel =
                viewModel(factory = NewPlaylistViewModel.getFactory())

            NewPlaylistScreen(
                viewModel = vm,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TrackDetails.route,
            arguments = listOf(navArgument("trackId") { type = NavType.LongType })
        ) { backStackEntry ->
            val trackId = backStackEntry.arguments?.getLong("trackId") ?: 0L

            TrackDetailsScreen(
                trackId = trackId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Playlist.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L

            val vm: PlaylistViewModel = viewModel(
                factory = PlaylistViewModel.getFactory(id)
            )

            PlaylistScreen(
                modifier = Modifier,
                playlistViewModel = vm,
                onTrackClick = { trackId ->
                    navController.navigate(Screen.TrackDetails.createRoute(trackId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
