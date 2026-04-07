package com.example.playlistmaker.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.api.FavoriteTracksRepository
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface FavoritesState {
    object Loading : FavoritesState
    object Empty : FavoritesState
    data class Content(val tracks: List<Track>) : FavoritesState
}

class FavoritesViewModel(
    private val favoriteTracksRepository: FavoriteTracksRepository
) : ViewModel() {

    fun deleteTrack(track: Track) {
        viewModelScope.launch {
            favoriteTracksRepository.updateTrackFavoriteStatus(track, false)
        }
    }

    private val _state = MutableStateFlow<FavoritesState>(FavoritesState.Loading)
    val state: StateFlow<FavoritesState> = _state

    init {
        viewModelScope.launch {
            favoriteTracksRepository.getFavoriteTracks().collect { tracks ->
                if (tracks.isEmpty()) {
                    _state.value = FavoritesState.Empty
                } else {
                    _state.value = FavoritesState.Content(tracks.reversed())
                }
            }
        }
    }
}