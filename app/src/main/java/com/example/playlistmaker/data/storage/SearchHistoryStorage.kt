package com.example.playlistmaker.data.storage

interface SearchHistoryStorage {
    suspend fun getHistory(): List<String>
    suspend fun addSearchQuery(query: String)
    suspend fun clearHistory()
}