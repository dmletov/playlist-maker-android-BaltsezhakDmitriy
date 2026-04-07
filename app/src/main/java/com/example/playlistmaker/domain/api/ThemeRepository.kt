package com.example.playlistmaker.domain.api

import kotlinx.coroutines.flow.StateFlow

interface ThemeRepository {
    fun isDarkTheme(): Boolean
    fun saveTheme(isDark: Boolean)
    fun getThemeFlow(): StateFlow<Boolean>
}