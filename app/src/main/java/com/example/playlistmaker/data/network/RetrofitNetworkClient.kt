package com.example.playlistmaker.data.network

import com.example.playlistmaker.data.dto.BaseResponse
import com.example.playlistmaker.data.dto.TracksSearchRequest
import com.example.playlistmaker.domain.ITunesApiService
import com.example.playlistmaker.domain.NetworkClient
import java.io.IOException
import javax.net.ssl.SSLHandshakeException

class RetrofitNetworkClient(
    private val api: ITunesApiService
) : NetworkClient {

    override suspend fun doRequest(dto: Any): BaseResponse {
        return try {
            when (dto) {
                is TracksSearchRequest -> {
                    api.searchTracks(query = dto.expression.trim()).apply {
                        resultCode = 200
                    }
                }
                else -> BaseResponse().apply { resultCode = 400 }
            }
        } catch (_: SSLHandshakeException) {
            BaseResponse().apply { resultCode = -2 }
        } catch (_: IOException) {
            BaseResponse().apply { resultCode = -1 }
        } catch (_: Exception) {
            BaseResponse().apply { resultCode = -3 }
        }
    }
}
