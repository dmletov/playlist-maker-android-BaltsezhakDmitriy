package com.example.playlistmaker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.domain.api.ThemeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SettingsViewModel(
    private val themeRepository: ThemeRepository
) : ViewModel() {
    val isDarkTheme: StateFlow<Boolean> = themeRepository.getThemeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = themeRepository.isDarkTheme()
        )

    fun updateTheme(isDark: Boolean) {
        themeRepository.saveTheme(isDark)
    }

    companion object {
        fun getFactory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    themeRepository = Creator.getThemeRepository()
                ) as T
            }
        }
    }
}