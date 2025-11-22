package com.example.playlistmaker.ui.search

import com.example.playlistmaker.domain.Track

sealed class SearchState {
    object Initial: SearchState() // Первоначальное cостояние экрана
    object Searching: SearchState() // Cостояние экрана при начале поиска
    object NothingFound: SearchState() // Cостояние экрана если результатов поиска нет
    data class Success(val list: List<Track>): SearchState() // Cостояние экрана при успешном завершении поиска
    data class Fail(val error: String): SearchState() // Cостояние экрана, если при запросе к серверу произошла ошибка
}