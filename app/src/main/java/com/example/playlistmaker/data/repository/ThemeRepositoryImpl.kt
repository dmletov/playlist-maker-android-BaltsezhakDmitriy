package com.example.playlistmaker.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.playlistmaker.domain.api.ThemeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeRepositoryImpl(context: Context) : ThemeRepository {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _themeFlow = MutableStateFlow(isDarkTheme())

    override fun isDarkTheme(): Boolean {
        return sharedPreferences.getBoolean(THEME_KEY, false)
    }

    override fun saveTheme(isDark: Boolean) {
        sharedPreferences.edit().putBoolean(THEME_KEY, isDark).apply()
        _themeFlow.value = isDark
    }
    override fun getThemeFlow(): StateFlow<Boolean> = _themeFlow.asStateFlow()
    companion object {
        private const val PREFS_NAME = "playlist_maker_preferences"
        private const val THEME_KEY = "key_dark_theme"
    }
}