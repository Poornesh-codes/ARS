package com.ars.activityrecognition.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationMs: Long,
    val dominantActivityIndex: Int,
    val totalWindows: Int,
    // Comma-separated counts for the 6 activities in index order (0..5)
    val activityCountsCsv: String,
    // Comma-separated durations in ms for the 6 activities in index order (0..5)
    val activityDurationsMsCsv: String
)
