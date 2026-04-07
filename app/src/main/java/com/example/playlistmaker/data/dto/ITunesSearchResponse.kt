package com.example.playlistmaker.data.dto

data class ITunesSearchResponse(
    val resultCount: Int,
    val results: List<ITunesTrackDto>
) : BaseResponse()

data class ITunesTrackDto(
    val trackId: Long?,
    val trackName: String?,
    val artistName: String?,
    val trackTimeMillis: Long?,
    val artworkUrl100: String?,
    val collectionName: String?,
    val releaseDate: String?,
    val primaryGenreName: String?,
    val country: String?,
    val previewUrl: String?
)