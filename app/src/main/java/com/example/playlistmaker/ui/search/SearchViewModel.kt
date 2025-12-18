package com.example.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.repository.SearchHistoryRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val historyRepository: SearchHistoryRepository
) : ViewModel() {

    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState = _searchScreenState.asStateFlow()

    private val _history = MutableStateFlow<List<String>>(emptyList())
    val history = _history.asStateFlow()

    private var lastQuery: String = ""

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            _history.value = historyRepository.getEntries()
        }
    }

    fun addToHistory(query: String) {
        historyRepository.addEntry(query)
        loadHistory()
    }

    fun search(whatSearch: String) {
        val query = whatSearch.trim()

        if (query.isBlank()) {
            _searchScreenState.update { SearchState.Initial }
            loadHistory()
            return
        }

        lastQuery = query

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _searchScreenState.update { SearchState.Searching }

                val list = tracksRepository.searchTracks(expression = query)

                addToHistory(query)

                if (list.isEmpty()) {
                    _searchScreenState.update { SearchState.NothingFound }
                } else {
                    _searchScreenState.update { SearchState.Success(list = list) }
                }
            } catch (e: IOException) {
                _searchScreenState.update { SearchState.Fail(e.message.orEmpty()) }
            } catch (e: Exception) {
                _searchScreenState.update { SearchState.Fail(e.message.orEmpty()) }
            }
        }
    }

    fun retry() {
        if (lastQuery.isNotBlank()) search(lastQuery)
    }

    fun reset() {
        _searchScreenState.update { SearchState.Initial }
        lastQuery = ""
        loadHistory()
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SearchViewModel(
                        tracksRepository = Creator.tracksRepository,
                        historyRepository = Creator.searchHistoryRepository
                    ) as T
                }
            }
    }
}
