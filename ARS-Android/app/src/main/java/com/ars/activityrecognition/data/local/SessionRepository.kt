package com.ars.activityrecognition.data.local

import com.ars.activityrecognition.domain.ActivityType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class RecordedSession(
    val id: Long,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationMs: Long,
    val dominantActivity: ActivityType,
    val totalWindows: Int,
    val activityCounts: IntArray,
    val activityDurationsMs: LongArray
)

class SessionRepository(private val dao: ArsDao) {

    fun observeSessions(): Flow<List<RecordedSession>> =
        dao.observeAllSessions().map { list -> list.map { it.toDomain() } }

    suspend fun startSession(startTimeMs: Long): Long {
        val entity = SessionEntity(
            startTimeMs = startTimeMs,
            endTimeMs = startTimeMs,
            durationMs = 0L,
            dominantActivityIndex = ActivityType.STANDING.index,
            totalWindows = 0,
            activityCountsCsv = "0,0,0,0,0,0",
            activityDurationsMsCsv = "0,0,0,0,0,0"
        )
        return dao.insertSession(entity)
    }

    suspend fun recordPrediction(
        sessionId: Long,
        timestampMs: Long,
        activity: ActivityType,
        topScore: Float,
        inferenceTimeMs: Float
    ) {
        dao.insertPrediction(
            ActivityPredictionEntity(
                sessionId = sessionId,
                timestampMs = timestampMs,
                activityIndex = activity.index,
                topScore = topScore,
                inferenceTimeMs = inferenceTimeMs
            )
        )
    }

    suspend fun finishSession(
        sessionId: Long,
        startTimeMs: Long,
        endTimeMs: Long,
        activityCounts: IntArray,
        activityDurationsMs: LongArray
    ) {
        val totalWindows = activityCounts.sum()
        val dominantIdx = activityDurationsMs.indices.maxByOrNull { activityDurationsMs[it] }
            ?: ActivityType.STANDING.index
        val durationMs = (endTimeMs - startTimeMs).coerceAtLeast(0L)
        dao.updateSession(
            SessionEntity(
                id = sessionId,
                startTimeMs = startTimeMs,
                endTimeMs = endTimeMs,
                durationMs = durationMs,
                dominantActivityIndex = dominantIdx,
                totalWindows = totalWindows,
                activityCountsCsv = activityCounts.joinToString(","),
                activityDurationsMsCsv = activityDurationsMs.joinToString(",")
            )
        )
    }

    suspend fun getPredictionsForSession(sessionId: Long): List<ActivityPredictionEntity> =
        dao.getPredictionsForSession(sessionId)

    suspend fun deleteSession(sessionId: Long) {
        dao.deleteSession(sessionId)
    }

    private fun SessionEntity.toDomain(): RecordedSession {
        val counts = activityCountsCsv.split(",").mapNotNull { it.toIntOrNull() }.let {
            if (it.size == 6) it.toIntArray() else IntArray(6)
        }
        val durations = activityDurationsMsCsv.split(",").mapNotNull { it.toLongOrNull() }.let {
            if (it.size == 6) it.toLongArray() else LongArray(6)
        }
        return RecordedSession(
            id = id,
            startTimeMs = startTimeMs,
            endTimeMs = endTimeMs,
            durationMs = durationMs,
            dominantActivity = ActivityType.fromIndex(dominantActivityIndex),
            totalWindows = totalWindows,
            activityCounts = counts,
            activityDurationsMs = durations
        )
    }
}
