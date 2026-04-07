package com.example.playlistmaker.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.playlistmaker.creator.Creator

class FavoritesViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
            return FavoritesViewModel(
                favoriteTracksRepository = Creator.getFavoriteTracksRepository()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}