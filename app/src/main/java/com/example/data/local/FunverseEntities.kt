package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val episodeId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val episodeId: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long = System.currentTimeMillis(),
    val completed: Boolean = false
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val episodeId: String,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val progressPercent: Int,
    val status: String, // DOWNLOADING, COMPLETED, FAILED
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_streams")
data class CustomStreamEntity(
    @PrimaryKey val id: String,
    val title: String,
    val url: String,
    val protocol: String, // HTTP_MP4, HLS, DASH
    val createdAt: Long = System.currentTimeMillis()
)
