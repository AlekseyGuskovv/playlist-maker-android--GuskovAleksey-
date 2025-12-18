package com.example.playlistmaker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SearchHistoryPreferences(
    private val dataStore: DataStore<Preferences>,
    private val coroutineScope: CoroutineScope = CoroutineScope(
        CoroutineName("search-history-preferences") + SupervisorJob()
    )
) {

    fun addEntry(word: String) {
        val w = word.trim()
        if (w.isEmpty()) return

        coroutineScope.launch {
            dataStore.edit { preferences ->
                val historyString = preferences[KEY_HISTORY].orEmpty()

                val history = if (historyString.isNotEmpty()) {
                    historyString.split(SEPARATOR).toMutableList()
                } else {
                    mutableListOf()
                }

                history.remove(w)       // убираем дубль
                history.add(0, w)       // новый — в начало

                val limited = history.take(MAX_ENTRIES)
                preferences[KEY_HISTORY] = limited.joinToString(SEPARATOR)
            }
        }
    }

    suspend fun getEntries(): List<String> {
        val prefs = dataStore.data.first()
        val historyString = prefs[KEY_HISTORY].orEmpty()

        if (historyString.isBlank()) return emptyList()

        return historyString
            .split(SEPARATOR)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_ENTRIES)
    }

    private companion object {
        private val KEY_HISTORY = stringPreferencesKey("search_history")
        private const val MAX_ENTRIES = 10
        private const val SEPARATOR = ","
    }
}
