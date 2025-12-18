package com.example.playlistmaker.domain

data class Track(
    val id: Long,
    val trackName: String,
    val artistName: String,
    val collectionName: String? = null,
    val trackTime: String,
    val artworkUrl: String? = null,
    val favorite: Boolean = false,
    val playlistId: Long? = null
)
