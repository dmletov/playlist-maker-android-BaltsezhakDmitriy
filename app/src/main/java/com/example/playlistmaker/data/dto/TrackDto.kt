package com.example.playlistmaker.data.dto

data class TrackDto(
    val id: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
    val playlistId: Long = 0,
    val image: String = "",
    var favorite: Boolean = false,
    var genre: String = "",
    var album: String = "",
    var year: String = "",
    var country: String = ""
)
