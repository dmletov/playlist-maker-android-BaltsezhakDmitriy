package com.example.playlistmaker.ui.trackdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.api.FavoriteTracksRepository
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TrackDetailsState {
    object Loading : TrackDetailsState
    data class Content(val track: Track, val isFavorite: Boolean) : TrackDetailsState
    data class Error(val message: String) : TrackDetailsState
}

class TrackDetailsViewModel(
    private val track: Track,
    private val favoriteTracksRepository: FavoriteTracksRepository,
    private val playlistsRepository: PlaylistsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<TrackDetailsState>(TrackDetailsState.Content(track, track.favorite))
    val state: StateFlow<TrackDetailsState> = _state

    init {
        checkFavoriteStatus()
    }

    private fun checkFavoriteStatus() {
        viewModelScope.launch {
            val dbTrack = favoriteTracksRepository.getTrackById(track.id)
            val isFavorite = dbTrack?.favorite ?: track.favorite
            val trackToDisplay = dbTrack ?: track.copy(favorite = isFavorite)

            _state.update {
                TrackDetailsState.Content(track = trackToDisplay, isFavorite = isFavorite)
            }
        }
    }

    fun toggleFavorite(currentTrack: Track) {
        viewModelScope.launch {
            val newStatus = !currentTrack.favorite
            favoriteTracksRepository.updateTrackFavoriteStatus(currentTrack, newStatus)
            _state.update {
                TrackDetailsState.Content(currentTrack.copy(favorite = newStatus), newStatus)
            }
            checkFavoriteStatus()
        }
    }
}