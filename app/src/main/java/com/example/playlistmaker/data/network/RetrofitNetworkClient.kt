package com.example.playlistmaker.data.network

import com.example.playlistmaker.data.dto.BaseResponse
import com.example.playlistmaker.data.dto.TrackDto
import com.example.playlistmaker.data.dto.TracksSearchRequest
import com.example.playlistmaker.data.dto.TracksSearchResponse
import com.example.playlistmaker.domain.api.NetworkClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Locale

class RetrofitNetworkClient : NetworkClient {

    private val iTunesBaseUrl = "https://itunes.apple.com"

    private val retrofit = Retrofit.Builder()
        .baseUrl(iTunesBaseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesService = retrofit.create(ITunesApi::class.java)

    override fun doRequest(dto: Any): BaseResponse {
        if (dto is TracksSearchRequest) {
            try {
                val resp = iTunesService.search(dto.expression).execute()
                val body = resp.body() ?: return BaseResponse().apply { resultCode = resp.code() }

                val tracks = body.results.map {
                    TrackDto(
                        id = it.trackId ?: 0L,
                        trackName = it.trackName ?: "Unknown Track",
                        artistName = it.artistName ?: "Unknown Artist",
                        trackTime = if (it.trackTimeMillis != null)
                            SimpleDateFormat("mm:ss", Locale.getDefault()).format(it.trackTimeMillis)
                        else "00:00",
                        image = it.artworkUrl100 ?: "",
                        album = it.collectionName ?: "",
                        year = getYearFromReleaseDate(it.releaseDate),
                        genre = it.primaryGenreName ?: "",
                        country = it.country ?: ""
                    )
                }

                return TracksSearchResponse(tracks).apply { resultCode = 200 }
            } catch (e: Exception) {
                e.printStackTrace()
                return BaseResponse().apply { resultCode = 500 }
            }
        } else {
            return BaseResponse().apply { resultCode = 400 }
        }
    }

    private fun getYearFromReleaseDate(date: String?): String {
        return if (!date.isNullOrEmpty() && date.length >= 4) {
            date.take(4)
        } else {
            ""
        }
    }
}