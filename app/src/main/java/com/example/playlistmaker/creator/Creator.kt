package com.example.playlistmaker.creator

import com.example.playlistmaker.data.local.Storage
import com.example.playlistmaker.data.network.RetrofitNetworkClient
import com.example.playlistmaker.data.network.TracksRepositoryImpl


object Creator {
    fun getTracksRepository(): TracksRepositoryImpl {
        return TracksRepositoryImpl(RetrofitNetworkClient(Storage()))
    }
}