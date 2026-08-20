package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val filePath: String,
    val thumbnailDrawableName: String? = null,
    val customThumbnailPath: String? = null,
    val durationMs: Long = 0L,
    val resolution: String = "4K",
    val fps: Int = 60,
    val fileSizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val filterName: String = "None",
    val aspectRatio: String = "16:9",
    val isFavorite: Boolean = false,
    val speedMultiplier: Float = 1.0f,
    val isPhoto: Boolean = false
) {
    fun getFormattedDuration(): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    fun getFormattedSize(): String {
        val mb = fileSizeBytes / (1024.0 * 1024.0)
        return if (mb >= 1024) {
            String.format("%.2f GB", mb / 1024.0)
        } else {
            String.format("%.1f MB", mb)
        }
    }
}
