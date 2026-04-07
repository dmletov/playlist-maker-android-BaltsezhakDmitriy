package com.example.playlistmaker.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.playlistmaker.data.db.entity.PlaylistEntity
import com.example.playlistmaker.data.db.entity.PlaylistTrackCrossRef
import com.example.playlistmaker.data.db.entity.TrackEntity
import com.example.playlistmaker.data.db.entity.TrackWithOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistMakerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: TrackEntity)
    @Query("SELECT * FROM track_table WHERE id = :trackId")
    suspend fun getTrackById(trackId: Long): TrackEntity?
    @Query("SELECT * FROM track_table WHERE is_favorite = 1 ORDER BY favorite_timestamp ASC")
    fun getFavoriteTracks(): Flow<List<TrackEntity>>
    @Query("UPDATE track_table SET is_favorite = :isFavorite, favorite_timestamp = :timestamp WHERE id = :trackId")
    suspend fun updateTrackFavoriteStatus(trackId: Long, isFavorite: Boolean, timestamp: Long)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long
    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)
    @Query("SELECT * FROM playlist_table ORDER BY id DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>
    @Query("SELECT * FROM playlist_table WHERE id = :playlistId")
    fun getPlaylistById(playlistId: Long): Flow<PlaylistEntity?>
    @Query("SELECT COUNT(trackId) FROM playlist_track_cross_ref WHERE playlistId = :playlistId")
    suspend fun getTrackCountForPlaylist(playlistId: Long): Int
    @Query("DELETE FROM playlist_table WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrIgnoreTrack(track: TrackEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrackToPlaylist(crossRef: PlaylistTrackCrossRef)
    @Query("SELECT * FROM playlist_track_cross_ref WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun getTrackCrossRef(playlistId: Long, trackId: Long): PlaylistTrackCrossRef?
    @Query("SELECT MAX(orderIndex) FROM playlist_track_cross_ref WHERE playlistId = :playlistId")
    suspend fun getMaxTrackOrderIndex(playlistId: Long): Long?
    @Transaction
    @Query("""
        SELECT track_table.*, playlist_track_cross_ref.orderIndex 
        FROM track_table 
        INNER JOIN playlist_track_cross_ref ON track_table.id = playlist_track_cross_ref.trackId 
        WHERE playlist_track_cross_ref.playlistId = :playlistId 
        ORDER BY playlist_track_cross_ref.orderIndex DESC
    """)
    fun getTracksForPlaylist(playlistId: Long): Flow<List<TrackWithOrder>>
    @Transaction
    @Query("""
        SELECT track_table.*, playlist_track_cross_ref.orderIndex 
        FROM track_table 
        INNER JOIN playlist_track_cross_ref ON track_table.id = playlist_track_cross_ref.trackId 
        WHERE playlist_track_cross_ref.playlistId = :playlistId 
        ORDER BY playlist_track_cross_ref.orderIndex DESC
    """)
    suspend fun getTracksListForPlaylist(playlistId: Long): List<TrackWithOrder>
    @Query("DELETE FROM playlist_track_cross_ref WHERE playlistId = :playlistId")
    suspend fun deleteAllTracksFromPlaylist(playlistId: Long)

}

