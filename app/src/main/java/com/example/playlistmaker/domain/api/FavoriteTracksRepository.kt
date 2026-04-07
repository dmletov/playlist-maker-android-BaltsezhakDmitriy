package com.example.playlistmaker.domain.api

import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface FavoriteTracksRepository {
    fun getFavoriteTracks(): Flow<List<Track>>
    suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean)
    suspend fun getTrackById(trackId: Long): Track?
}