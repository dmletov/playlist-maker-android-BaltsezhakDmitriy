package com.example.playlistmaker.ui.search

import com.example.playlistmaker.domain.models.Track

sealed interface SearchState {
    object Initial : SearchState
    object Loading : SearchState
    data class Content(val tracks: List<Track>) : SearchState
    object Error : SearchState
    object Empty : SearchState
}