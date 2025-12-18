package com.example.playlistmaker.domain.model

import com.example.playlistmaker.domain.Track

data class Playlist(
    val id: Long = 0,
    val name: String,
    val description: String,
    val coverImageUri: String? = null,
    val tracks: List<Track>,
    val tracksCount: Int
)
