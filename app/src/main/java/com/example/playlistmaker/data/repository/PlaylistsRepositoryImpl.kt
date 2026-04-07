package com.example.playlistmaker.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import com.example.playlistmaker.data.db.dao.PlaylistMakerDao
import com.example.playlistmaker.data.db.entity.PlaylistEntity
import com.example.playlistmaker.data.db.entity.PlaylistTrackCrossRef
import com.example.playlistmaker.data.db.mapper.toDomainPlaylist
import com.example.playlistmaker.data.db.mapper.toDomainTrack
import com.example.playlistmaker.data.db.mapper.toEntity
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.models.Playlist
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistsRepositoryImpl(
    private val database: PlaylistMakerDao,
    private val context: Context
) : PlaylistsRepository {

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return database.getPlaylistById(playlistId)
            .flatMapLatest { playlistEntity ->
                if (playlistEntity == null) return@flatMapLatest flow<Playlist?> { emit(null) }

                database.getTracksForPlaylist(playlistId)
                    .map { tracksWithOrder ->
                        val tracks = tracksWithOrder.map { it.trackEntity.toDomainTrack() }
                        playlistEntity.toDomainPlaylist(tracks)
                    }
            }
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return database.getAllPlaylists().flatMapLatest { entities ->
            flow {
                val playlists = entities.map { entity ->
                    val tracksWithOrder = database.getTracksListForPlaylist(entity.id)
                    val tracks = tracksWithOrder.map { it.trackEntity.toDomainTrack() }
                    entity.toDomainPlaylist(tracks)
                }
                emit(playlists)
            }
        }
    }

    override suspend fun addNewPlaylist(name: String, description: String, imagePath: String?) {
        val newPlaylistEntity = PlaylistEntity(
            name = name,
            description = description,
            imagePath = imagePath,
            tracksCount = 0
        )
        database.insertPlaylist(newPlaylistEntity)
    }

    override suspend fun saveImageToPrivateStorage(uri: String, fileName: String): String {
        try {
            val filePath = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "albums")
            if (!filePath.exists()) {
                filePath.mkdirs()
            }
            val file = File(filePath, fileName)
            val inputStream = context.contentResolver.openInputStream(Uri.parse(uri))
            val outputStream = FileOutputStream(file)
            BitmapFactory.decodeStream(inputStream)
                .compress(Bitmap.CompressFormat.JPEG, 30, outputStream)
            return file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    override suspend fun addTrackToPlaylist(track: Track, playlist: Playlist): Boolean {
        val existingCrossRef = database.getTrackCrossRef(playlist.id, track.id)
        if (existingCrossRef != null) {
            return false
        }
        database.insertOrIgnoreTrack(track.toEntity())

        val maxOrderIndex = database.getMaxTrackOrderIndex(playlist.id) ?: 0
        val nextOrderIndex = maxOrderIndex + 1
        val crossRef = PlaylistTrackCrossRef(
            playlistId = playlist.id,
            trackId = track.id,
            orderIndex = nextOrderIndex
        )
        database.insertTrackToPlaylist(crossRef)

        val currentCount = database.getTrackCountForPlaylist(playlist.id)
        val updatedPlaylistEntity = playlist.toEntity(currentCount)
        database.updatePlaylist(updatedPlaylistEntity)
        return true
    }

    override suspend fun deletePlaylistById(id: Long) {
        database.deletePlaylist(id)
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        database.deleteAllTracksFromPlaylist(playlistId)
        database.deletePlaylist(playlistId)
    }
    override suspend fun deleteTrackFromPlaylist(trackId: Long, playlistId: Long) {}
}