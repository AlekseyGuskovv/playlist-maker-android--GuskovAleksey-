package com.example.playlistmaker.creator

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import com.example.playlistmaker.data.network.PlaylistsRepositoryImpl
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.network.RetrofitNetworkClient
import com.example.playlistmaker.data.network.TracksRepositoryImpl
import com.example.playlistmaker.data.network.SearchHistoryRepositoryImpl
import com.example.playlistmaker.domain.ITunesApiService
import com.example.playlistmaker.domain.NetworkClient
import com.example.playlistmaker.domain.repository.PlaylistsRepository
import com.example.playlistmaker.domain.repository.SearchHistoryRepository
import com.example.playlistmaker.domain.repository.TracksRepository
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import com.example.playlistmaker.data.preferences.SearchHistoryPreferences

private const val ITUNES_API_BASE_URL = "https://itunes.apple.com/"
private const val NETWORK_TIMEOUT_SECONDS = 30L
private const val DB_NAME = "playlist_maker_db"

object Creator {
    private lateinit var database: AppDatabase

    fun init(context: Context) {
        if (::database.isInitialized) return

        database = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            DB_NAME
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    private fun requireDb(): AppDatabase {
        check(::database.isInitialized) {
        }
        return database
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(object : Dns {
                override fun lookup(hostname: String): List<InetAddress> {
                    val all = Dns.SYSTEM.lookup(hostname)
                    val ipv4 = all.filterIsInstance<Inet4Address>()
                    return ipv4.ifEmpty { all }
                }
            })
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
            .connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(ITUNES_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val itunesApiService: ITunesApiService by lazy {
        retrofit.create(ITunesApiService::class.java)
    }

    private val networkClient: NetworkClient by lazy {
        RetrofitNetworkClient(itunesApiService)
    }

    val tracksRepository: TracksRepository by lazy {
        TracksRepositoryImpl(
            networkClient = networkClient,
            database = requireDb()
        )
    }

    val playlistsRepository: PlaylistsRepository by lazy {
        PlaylistsRepositoryImpl(
            database = requireDb()
        )
    }

    private lateinit var searchHistoryPreferences: SearchHistoryPreferences

    fun initSearchHistory(dataStore: DataStore<Preferences>) {
        searchHistoryPreferences = SearchHistoryPreferences(dataStore)
    }

    val searchHistoryRepository: SearchHistoryRepository by lazy {
        SearchHistoryRepositoryImpl(searchHistoryPreferences)
    }
}
