package com.example.playlistmaker.ui.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlaylistsViewModel : ViewModel() {
    private val playlistsRepository: PlaylistsRepository = Creator.getPlaylistsRepository()
    private val tracksRepository: TracksRepository = Creator.getTracksRepository()

    val playlists: Flow<List<Playlist>> = playlistsRepository.getAllPlaylists()

    fun createNewPlayList(namePlaylist: String, description: String, imageUri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            var savedImagePath: String? = null
            if (!imageUri.isNullOrBlank()) {
                val fileName = "playlist_cover_${System.currentTimeMillis()}.jpg"
                savedImagePath = playlistsRepository.saveImageToPrivateStorage(
                    uri = imageUri,
                    fileName = fileName
                )
            }
            playlistsRepository.addNewPlaylist(
                name = namePlaylist,
                description = description,
                imagePath = savedImagePath
            )
        }
    }

    fun addTrackToPlaylist(track: Track, playlist: Playlist) {
        viewModelScope.launch {
            playlistsRepository.addTrackToPlaylist(track, playlist)
        }
    }

    private val _currentPlaylist = MutableStateFlow<Playlist?>(null)
    val currentPlaylist: StateFlow<Playlist?> = _currentPlaylist.asStateFlow()

    fun getPlaylistById(id: Long) {
        viewModelScope.launch {
            playlistsRepository.getPlaylist(id).collect { playlist ->
                _currentPlaylist.value = playlist
            }
        }
    }
    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch(Dispatchers.IO) {
            playlistsRepository.deletePlaylist(playlist.id)
        }
    }
}