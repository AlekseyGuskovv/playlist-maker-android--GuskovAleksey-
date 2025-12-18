package com.example.playlistmaker.ui.navigation
sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Search : Screen("search")
    object Settings : Screen("settings")
    object Playlists : Screen("playlists")
    object Favorites : Screen("favorites")
    object CreatePlaylist : Screen("create_playlist")

    object Playlist : Screen("playlist/{id}") {
        fun createRoute(id: Long) = "playlist/$id"
    }

    object TrackDetails : Screen("track/{trackId}") {
        fun createRoute(trackId: Long) = "track/$trackId"
    }
}
