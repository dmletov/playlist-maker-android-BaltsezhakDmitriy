package com.example.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.playlistmaker.creator.Creator

class SearchViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            return SearchViewModel(
                tracksRepository = Creator.getTracksRepository(),
                historyRepository = Creator.getSearchHistoryRepository()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}