package com.example.playlistmaker.domain.repository

import com.example.playlistmaker.domain.Track

interface TracksRepository {
    suspend fun searchTracks(expression: String): List<Track>
    suspend fun getTrackById(id: Long): Track?
    suspend fun setFavorite(id: Long, favorite: Boolean)
    suspend fun getFavoriteTracks(): List<Track>
}
