package com.example.playlistmaker

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.playlistmaker.creator.Creator

private val Application.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "search_history"
)

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        Creator.init(applicationContext)
        Creator.initSearchHistory(dataStore)
    }
}
