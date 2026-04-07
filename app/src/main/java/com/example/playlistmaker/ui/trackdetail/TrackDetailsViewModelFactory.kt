package com.example.playlistmaker.ui.trackdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.models.Track

class TrackDetailsViewModelFactory(
    private val track: Track,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrackDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrackDetailsViewModel(
                track = track,
                favoriteTracksRepository = Creator.getFavoriteTracksRepository(),
                playlistsRepository = Creator.getPlaylistsRepository()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}