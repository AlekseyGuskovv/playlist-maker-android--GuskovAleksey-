package com.example.playlistmaker.data.network

import android.util.Log
import com.example.playlistmaker.data.dto.TrackDto
import com.example.playlistmaker.data.dto.TracksSearchRequest
import com.example.playlistmaker.data.dto.TracksSearchResponse
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.entity.FavoriteTrackEntity
import com.example.playlistmaker.data.db.entity.TrackEntity
import com.example.playlistmaker.domain.NetworkClient
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.repository.TracksRepository
import java.io.IOException
import kotlin.math.abs
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    database: AppDatabase
) : TracksRepository {

    private val trackDao = database.trackDao()
    private val favoriteDao = database.favoriteDao()

    override suspend fun searchTracks(expression: String): List<Track> {
        val query = expression.trim()
        if (query.isBlank()) return emptyList()

        val response = networkClient.doRequest(TracksSearchRequest(query))

        return if (response is TracksSearchResponse) {

            Log.d(
                "SEARCH",
                "results size = ${response.results.size}, first = ${response.results.firstOrNull()?.trackName}"
            )

            val tracks = response.results.mapNotNull { it.toDomainSafe() }

            trackDao.insertAll(tracks.map { it.toTrackEntity() })

            tracks
        } else {
            throw IOException("Network error: resultCode=${response.resultCode}")
        }
    }

    override suspend fun getTrackById(id: Long): Track? {
        val entity = trackDao.getTrackById(id) ?: return null
        val isFav = favoriteDao.isFavorite(id)
        return entity.toDomain(favorite = isFav)
    }

    override suspend fun setFavorite(id: Long, favorite: Boolean) {
        if (favorite) {
            val track = trackDao.getTrackById(id) ?: return
            favoriteDao.add(track.toFavoriteEntity())
        } else {
            favoriteDao.remove(id)
        }
    }

    override suspend fun getFavoriteTracks(): List<Track> {
        return favoriteDao.getFavorites().map { it.toDomain() }
    }

    private fun TrackDto.toDomainSafe(): Track? {
        val name = trackName?.trim().orEmpty()
        val artist = artistName?.trim().orEmpty()
        if (name.isBlank() || artist.isBlank()) return null

        val ms = trackTimeMillis ?: 0L
        val minutes = ms / 60000
        val seconds = (ms % 60000) / 1000
        val time = String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)

        val safeId = id ?: abs((name + "_" + artist).hashCode().toLong())

        return Track(
            id = safeId,
            trackName = name,
            artistName = artist,
            trackTime = time,
            artworkUrl = artworkUrl100,
            favorite = false
        )
    }

    private fun Track.toTrackEntity(): TrackEntity = TrackEntity(
        trackId = id,
        trackName = trackName,
        artistName = artistName,
        trackTimeMillis = parseTrackTimeMillis(trackTime),
        artworkUrl100 = artworkUrl
    )

    private fun TrackEntity.toDomain(favorite: Boolean): Track = Track(
        id = trackId,
        trackName = trackName,
        artistName = artistName,
        trackTime = formatMillis(trackTimeMillis),
        artworkUrl = artworkUrl100,
        favorite = favorite
    )

    private fun TrackEntity.toFavoriteEntity(): FavoriteTrackEntity = FavoriteTrackEntity(
        trackId = trackId,
        trackName = trackName,
        artistName = artistName,
        trackTimeMillis = trackTimeMillis,
        artworkUrl100 = artworkUrl100,
        addedAt = System.currentTimeMillis()
    )

    private fun FavoriteTrackEntity.toDomain(): Track = Track(
        id = trackId,
        trackName = trackName,
        artistName = artistName,
        trackTime = formatMillis(trackTimeMillis),
        artworkUrl = artworkUrl100,
        favorite = true
    )

    private fun formatMillis(ms: Long): String {
        val minutes = ms / 60000
        val seconds = (ms % 60000) / 1000
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    }

    private fun parseTrackTimeMillis(time: String?): Long {
        val t = time ?: return 0L
        val parts = t.split(":")
        if (parts.size != 2) return 0L
        val m = parts[0].toLongOrNull() ?: return 0L
        val s = parts[1].toLongOrNull() ?: return 0L
        return m * 60_000L + s * 1_000L
    }
}
