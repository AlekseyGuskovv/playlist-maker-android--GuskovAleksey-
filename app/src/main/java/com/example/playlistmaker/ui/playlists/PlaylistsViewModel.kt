package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.model.Playlist
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val playlistsRepository: PlaylistsRepository
) : ViewModel() {

    // список плейлистов
    val playlists: StateFlow<List<Playlist>> =
        playlistsRepository.getPlaylists()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // сообщения для Toast
    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    fun mergePlaylists(fromId: Long, toId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val (fromName, toName) = playlistsRepository.mergePlaylists(fromId, toId)
            _toast.tryEmit("$fromName слит с $toName")
        }
    }

    companion object {
        fun getFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlaylistsViewModel(Creator.playlistsRepository) as T
                }
            }
    }
}
