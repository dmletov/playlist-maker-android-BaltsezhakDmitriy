package com.example.playlistmaker.creator

import android.content.Context
import androidx.room.Room
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.dao.PlaylistMakerDao
import com.example.playlistmaker.data.network.RetrofitNetworkClient
import com.example.playlistmaker.data.repository.FavoriteTracksRepositoryImpl
import com.example.playlistmaker.data.repository.PlaylistsRepositoryImpl
import com.example.playlistmaker.data.repository.SearchHistoryRepositoryImpl
import com.example.playlistmaker.data.repository.ThemeRepositoryImpl
import com.example.playlistmaker.data.repository.TracksRepositoryImpl
import com.example.playlistmaker.data.storage.SearchHistoryStorageImpl
import com.example.playlistmaker.domain.api.FavoriteTracksRepository
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.api.SearchHistoryRepository
import com.example.playlistmaker.domain.api.ThemeRepository
import com.example.playlistmaker.domain.api.TracksRepository

object Creator {
    private lateinit var applicationContext: Context
    private lateinit var database: AppDatabase
    private lateinit var dao: PlaylistMakerDao
    private lateinit var themeRepository: ThemeRepository

    fun init(context: Context) {
        applicationContext = context.applicationContext
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "playlist-maker-database"
        ).build()
        dao = database.playlistMakerDao()
        themeRepository = ThemeRepositoryImpl(applicationContext)
    }

    private val networkClient by lazy {
        RetrofitNetworkClient()
    }

    private val searchHistoryStorage by lazy {
        SearchHistoryStorageImpl(applicationContext)
    }

    fun getTracksRepository(): TracksRepository {
        return TracksRepositoryImpl(
            networkClient = networkClient,
            database = dao
        )
    }

    fun getSearchHistoryRepository(): SearchHistoryRepository {
        return SearchHistoryRepositoryImpl(searchHistoryStorage)
    }

    fun getFavoriteTracksRepository(): FavoriteTracksRepository {
        return FavoriteTracksRepositoryImpl(dao)
    }

    fun getPlaylistsRepository(): PlaylistsRepository {
        return PlaylistsRepositoryImpl(
            database = dao,
            context = applicationContext
        )
    }

    fun getThemeRepository(): ThemeRepository {
        return themeRepository
    }
}