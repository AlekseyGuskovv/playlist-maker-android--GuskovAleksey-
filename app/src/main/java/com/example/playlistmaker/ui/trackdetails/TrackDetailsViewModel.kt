package com.example.playlistmaker.ui.trackdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class TrackDetailsState(
    val track: Track? = null
)

class TrackDetailsViewModel(
    private val tracksRepository: TracksRepository,
    private val playlistsRepository: PlaylistsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TrackDetailsState())
    val state: StateFlow<TrackDetailsState> = _state

    val playlists = playlistsRepository.getPlaylists()

    fun load(trackId: Long) {
        viewModelScope.launch {
            val track = tracksRepository.getTrackById(trackId)
            _state.value = TrackDetailsState(track = track)
        }
    }

    fun toggleFavorite() {
        val current = _state.value.track ?: return
        val newValue = !current.favorite

        viewModelScope.launch {
            tracksRepository.setFavorite(current.id, newValue)
            _state.value = _state.value.copy(track = current.copy(favorite = newValue))
        }
    }

    fun addToPlaylist(playlistId: Long) {
        val track = _state.value.track ?: return

        viewModelScope.launch {
            playlistsRepository.addTrackToPlaylist(playlistId, track)
        }
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return TrackDetailsViewModel(
                        tracksRepository = Creator.tracksRepository,
                        playlistsRepository = Creator.playlistsRepository
                    ) as T
                }
            }
    }
}
