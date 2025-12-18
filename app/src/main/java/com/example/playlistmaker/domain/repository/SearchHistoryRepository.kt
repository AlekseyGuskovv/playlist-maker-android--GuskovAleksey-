package com.example.playlistmaker.domain.repository

interface SearchHistoryRepository {

    fun addEntry(word: String)

    suspend fun getEntries(): List<String>
}
