package com.example.playlistmaker.data.network

import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.entity.PlaylistEntity
import com.example.playlistmaker.data.db.entity.TrackEntity
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.runBlocking
import java.util.Locale

class PlaylistsRepositoryImpl(
    database: AppDatabase
) : PlaylistsRepository {

    private val playlistDao = database.playlistDao()
    private val trackDao = database.trackDao()

    override suspend fun mergePlaylists(
        fromPlaylistId: Long,
        toPlaylistId: Long
    ): Pair<String, String> {

        val from = playlistDao.getPlaylistById(fromPlaylistId)
        val to = playlistDao.getPlaylistById(toPlaylistId)

        val fromIds = from.trackIds
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { it.toLongOrNull() }

        val toIds = to.trackIds
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { it.toLongOrNull() }

        val merged = toIds + fromIds.filter { it !in toIds }

        playlistDao.updatePlaylist(
            to.copy(
                trackIds = merged.joinToString(","),
                tracksCount = merged.size
            )
        )

        playlistDao.deletePlaylist(fromPlaylistId)

        return from.name to to.name
    }

    override fun getPlaylists(): Flow<List<Playlist>> {
        return playlistDao.getPlaylistsFlow().map { entities ->
            entities.map { it.toDomainEmptyTracks() }
        }
    }

    override fun getPlaylistsList(): List<Playlist> {
        return runBlocking(Dispatchers.IO) {
            playlistDao.getPlaylistsList().map { it.toDomainEmptyTracks() }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getPlaylist(id: Long): Flow<Playlist?> {
        return playlistDao.getPlaylistFlow(id).mapLatest { entity ->
            if (entity == null) return@mapLatest null

            val ids = entity.trackIds
                .split(",")
                .filter { it.isNotBlank() }
                .mapNotNull { it.toLongOrNull() }

            if (ids.isEmpty()) {
                return@mapLatest entity.toDomainWithTracks(emptyList())
            }

            val tracksFromDb = trackDao.getTracksByIds(ids)

            val byId = tracksFromDb.associateBy { it.trackId }
            val ordered = ids.mapNotNull { byId[it] }

            entity.toDomainWithTracks(ordered.map { it.toDomainTrack() })
        }
    }

    override fun addPlaylist(name: String, description: String?) {
        runBlocking(Dispatchers.IO) {
            playlistDao.insertPlaylist(
                PlaylistEntity(
                    name = name,
                    description = description.orEmpty(),
                    trackIds = "",
                    tracksCount = 0,
                    coverImageUri = null
                )
            )
        }
    }

    override fun addNewPlaylist(
        name: String,
        description: String,
        coverImageUri: String?
    ) {
        runBlocking(Dispatchers.IO) {
            playlistDao.insertPlaylist(
                PlaylistEntity(
                    name = name,
                    description = description,
                    trackIds = "",
                    tracksCount = 0,
                    coverImageUri = coverImageUri
                )
            )
        }
    }

    override suspend fun addTrackToPlaylist(playlistId: Long, track: Track) {
        trackDao.insert(track.toEntity())

        val playlist = playlistDao.getPlaylistById(playlistId)

        val ids = playlist.trackIds
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { it.toLongOrNull() }
            .toMutableList()

        if (ids.contains(track.id)) return

        ids.add(track.id)

        playlistDao.updatePlaylist(
            playlist.copy(
                trackIds = ids.joinToString(","),
                tracksCount = ids.size
            )
        )
    }
}

private fun PlaylistEntity.toDomainEmptyTracks(): Playlist {
    return Playlist(
        id = id,
        name = name,
        description = description,
        coverImageUri = coverImageUri,
        tracks = emptyList(),
        tracksCount = tracksCount
    )
}

private fun PlaylistEntity.toDomainWithTracks(tracks: List<Track>): Playlist {
    return Playlist(
        id = id,
        name = name,
        description = description,
        coverImageUri = coverImageUri,
        tracks = tracks,
        tracksCount = tracksCount
    )
}

private fun Track.toEntity(): TrackEntity {
    return TrackEntity(
        trackId = id,
        trackName = trackName,
        artistName = artistName,
        trackTimeMillis = parseTrackTimeMillis(trackTime),
        artworkUrl100 = artworkUrl
    )
}

private fun TrackEntity.toDomainTrack(): Track {
    return Track(
        id = trackId,
        trackName = trackName,
        artistName = artistName,
        trackTime = formatMillis(trackTimeMillis),
        artworkUrl = artworkUrl100,
        favorite = false
    )
}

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
