package com.example.playlistmaker.data.db.mapper

import com.example.playlistmaker.data.db.entity.PlaylistEntity
import com.example.playlistmaker.data.db.entity.TrackEntity
import com.example.playlistmaker.domain.models.Track
import com.example.playlistmaker.domain.models.Playlist


fun Track.toEntity(): TrackEntity = TrackEntity(
    id = this.id,
    trackName = this.trackName,
    artistName = this.artistName,
    trackTime = this.trackTime,
    image = this.image,
    genre = this.genre,
    album = this.album,
    year = this.year,
    country = this.country,
    isFavorite = this.favorite
)

fun TrackEntity.toDomainTrack(): Track = Track(
    id = this.id,
    trackName = this.trackName,
    artistName = this.artistName,
    trackTime = this.trackTime,
    playlistId = 0,
    image = this.image,
    favorite = this.isFavorite,
    genre = this.genre,
    album = this.album,
    year = this.year,
    country = this.country
)
fun Playlist.toEntity(tracksCount: Int): PlaylistEntity = PlaylistEntity(
    id = this.id,
    name = this.name,
    description = this.description,
    imagePath = this.imagePath,
    tracksCount = tracksCount
)

fun PlaylistEntity.toDomainPlaylist(tracks: List<Track> = emptyList()): Playlist = Playlist(
    id = this.id,
    name = this.name,
    description = this.description,
    tracks = tracks,
    imagePath = this.imagePath
)