package com.example.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.api.SearchHistoryRepository
import com.example.playlistmaker.domain.api.TracksRepository
import com.example.playlistmaker.domain.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val historyRepository: SearchHistoryRepository
) : ViewModel() {

    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Content(emptyList()))
    val searchScreenState = _searchScreenState.asStateFlow()

    private val _searchTextState = MutableStateFlow("")
    val searchTextState = _searchTextState.asStateFlow()

    private var latestSearchText: String? = null
    private var searchJob: Job? = null

    private val _historyState = MutableStateFlow<List<String>>(emptyList())
    val historyState = _historyState.asStateFlow()

    init {
        refreshHistory()
    }

    private fun refreshHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            val history = historyRepository.getSearchHistory().reversed()
            _historyState.value = history
        }
    }

    fun onSearchTextChanged(changedText: String) {
        _searchTextState.value = changedText
        searchDebounce(changedText)
    }

    fun search(whatSearch: String) {
        if (whatSearch.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.addSearchHistory(whatSearch)
            val history = historyRepository.getSearchHistory().reversed()
            _historyState.value = history

            _searchScreenState.value = SearchState.Loading
            val newState = when (val result = tracksRepository.searchTracks(whatSearch)) {
                is Resource.Success -> {
                    val tracks = result.data
                    if (tracks.isNullOrEmpty()) {
                        SearchState.Empty
                    } else {
                        SearchState.Content(tracks)
                    }
                }
                is Resource.Error -> {
                    SearchState.Error
                }
            }
            _searchScreenState.value = newState
        }
    }

    fun clearSearch() {
        _searchScreenState.value = SearchState.Initial
        _searchTextState.value = ""
        refreshHistory()
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.clearSearchHistory()
            _historyState.value = emptyList()
        }
    }

    fun searchDebounce(changedText: String) {
        if (latestSearchText == changedText) return
        latestSearchText = changedText
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_DELAY)
            search(changedText)
        }
    }

    fun refreshSearch() {
        latestSearchText?.let { search(it) }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_DELAY = 2000L
    }
}