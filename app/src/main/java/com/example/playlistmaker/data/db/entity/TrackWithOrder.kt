package com.example.playlistmaker.data.db.entity

import androidx.room.Embedded

data class TrackWithOrder(
    @Embedded
    val trackEntity: TrackEntity,
    val orderIndex: Long
)