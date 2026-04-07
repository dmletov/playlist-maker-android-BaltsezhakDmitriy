package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.db.dao.PlaylistMakerDao
import com.example.playlistmaker.data.dto.TracksSearchRequest
import com.example.playlistmaker.data.dto.TracksSearchResponse
import com.example.playlistmaker.domain.api.NetworkClient
import com.example.playlistmaker.domain.api.TracksRepository
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.Resource

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val database: PlaylistMakerDao
) : TracksRepository {

    override suspend fun searchTracks(expression: String): Resource<List<Track>> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        return when (response.resultCode) {
            200 -> {
                val tracksFromNetwork = (response as TracksSearchResponse).results.map { dto ->
                    Track(
                        id = dto.id,
                        trackName = dto.trackName,
                        artistName = dto.artistName,
                        trackTime = dto.trackTime,
                        playlistId = dto.playlistId,
                        image = dto.image,
                        favorite = false,
                        genre = dto.genre,
                        album = dto.album,
                        year = dto.year,
                        country = dto.country
                    )
                }
                val resultTracks = tracksFromNetwork.map { track ->
                    val cachedTrackEntity = database.getTrackById(track.id)
                    if (cachedTrackEntity != null) {
                        track.copy(favorite = cachedTrackEntity.isFavorite)
                    } else {
                        track
                    }
                }
                Resource.Success(resultTracks)
            }
            else -> {
                Resource.Error("Ошибка сервера")
            }
        }
    }
}