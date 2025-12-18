package com.example.playlistmaker.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: TracksRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Track>>(emptyList())
    val favorites = _favorites.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _favorites.value = repository.getFavoriteTracks()
        }
    }

    fun toggleFavorite(track: Track, favorite: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(track.id, favorite)
            _favorites.value = repository.getFavoriteTracks()
        }
    }

    companion object {
        fun getFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FavoritesViewModel(Creator.tracksRepository) as T
                }
            }
    }
}
