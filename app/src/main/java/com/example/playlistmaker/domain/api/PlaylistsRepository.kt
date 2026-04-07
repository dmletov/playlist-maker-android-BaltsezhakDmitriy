package com.example.playlistmaker.domain.api

import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {
    fun getPlaylist(playlistId: Long): Flow<Playlist?>
    fun getAllPlaylists(): Flow<List<Playlist>>
    suspend fun addNewPlaylist(name: String, description: String, imagePath: String?)
    suspend fun deletePlaylistById(id: Long)
    suspend fun saveImageToPrivateStorage(uri: String, fileName: String): String
    suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean
    suspend fun deletePlaylist(playlistId: Long)
    suspend fun deleteTrackFromPlaylist(trackId: Long, playlistId: Long)
}