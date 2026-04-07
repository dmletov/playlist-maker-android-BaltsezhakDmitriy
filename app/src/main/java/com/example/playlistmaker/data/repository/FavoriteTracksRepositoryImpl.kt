package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.db.dao.PlaylistMakerDao
import com.example.playlistmaker.data.db.mapper.toDomainTrack
import com.example.playlistmaker.data.db.mapper.toEntity
import com.example.playlistmaker.domain.api.FavoriteTracksRepository
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteTracksRepositoryImpl(
    private val database: PlaylistMakerDao
) : FavoriteTracksRepository {

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return database.getFavoriteTracks().map { entities ->
            entities.map { it.toDomainTrack() }
        }
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        val timestamp = if (isFavorite) System.currentTimeMillis() else 0L
        val existingTrack = database.getTrackById(track.id)
        if (existingTrack == null) {
            database.insertTrack(
                track.toEntity().copy(
                    isFavorite = isFavorite,
                    favoriteTimestamp = timestamp
                )
            )
        } else {
            database.updateTrackFavoriteStatus(track.id, isFavorite, timestamp)
        }
    }

    override suspend fun getTrackById(trackId: Long): Track? {
        return database.getTrackById(trackId)?.toDomainTrack()
    }
}