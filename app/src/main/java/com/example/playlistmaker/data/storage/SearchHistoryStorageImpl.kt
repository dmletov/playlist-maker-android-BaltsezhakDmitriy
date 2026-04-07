package com.example.playlistmaker.data.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "search_history_storage")

class SearchHistoryStorageImpl(private val context: Context) : SearchHistoryStorage {

    private val gson = Gson()
    private val historyKey = stringPreferencesKey("key_search_history")

    override suspend fun getHistory(): List<String> {
        val preferences = context.dataStore.data.first()
        val json = preferences[historyKey] ?: return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(json, type)
    }

    override suspend fun addSearchQuery(query: String) {
        val currentHistory = getHistory().toMutableList()
        if (currentHistory.contains(query)) {
            currentHistory.remove(query)
        }
        currentHistory.add(0, query)

        if (currentHistory.size > 10) {
            currentHistory.removeAt(currentHistory.lastIndex)
        }

        saveList(currentHistory)
    }

    override suspend fun clearHistory() {
        saveList(emptyList())
    }

    private suspend fun saveList(list: List<String>) {
        val json = gson.toJson(list)
        context.dataStore.edit { preferences ->
            preferences[historyKey] = json
        }
    }
}