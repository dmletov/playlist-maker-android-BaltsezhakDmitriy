package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.storage.SearchHistoryStorage
import com.example.playlistmaker.domain.api.SearchHistoryRepository

class SearchHistoryRepositoryImpl(
    private val historyStorage: SearchHistoryStorage
) : SearchHistoryRepository {

    override suspend fun getSearchHistory(): List<String> {
        return historyStorage.getHistory()
    }

    override suspend fun addSearchHistory(query: String) {
        historyStorage.addSearchQuery(query)
    }

    override suspend fun clearSearchHistory() {
        historyStorage.clearHistory()
    }
}