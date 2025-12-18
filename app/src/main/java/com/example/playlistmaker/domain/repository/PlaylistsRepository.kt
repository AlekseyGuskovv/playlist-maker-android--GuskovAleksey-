package com.example.playlistmaker.domain.repository

import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {

    fun getPlaylists(): Flow<List<Playlist>>

    fun getPlaylistsList(): List<Playlist>

    fun getPlaylist(id: Long): Flow<Playlist?>

    fun addPlaylist(name: String, description: String?)
    suspend fun addTrackToPlaylist(playlistId: Long, track: Track)
    fun addNewPlaylist(name: String, description: String, coverImageUri: String?)
    suspend fun mergePlaylists(fromPlaylistId: Long, toPlaylistId: Long): Pair<String, String>

}
