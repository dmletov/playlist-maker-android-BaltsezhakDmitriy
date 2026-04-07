package com.example.playlistmaker.domain.api

interface SearchHistoryRepository {
    suspend fun getSearchHistory(): List<String>
    suspend fun addSearchHistory(query: String)
    suspend fun clearSearchHistory()
}