package com.ars.activityrecognition.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.data.local.RecordedSession
import com.ars.activityrecognition.ui.components.ActivityBarChart
import com.ars.activityrecognition.ui.components.ActivityDonutChart
import com.ars.activityrecognition.ui.components.ArsCard
import com.ars.activityrecognition.ui.components.formatDuration
import com.ars.activityrecognition.ui.theme.ArsAccentCyan
import com.ars.activityrecognition.ui.theme.ArsAccentEmerald
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary
import java.util.Calendar

@Composable
fun AnalyticsScreen(sessions: List<RecordedSession>) {
    val totalDurationMs = sessions.sumOf { it.durationMs }
    val totalWindows = sessions.sumOf { it.totalWindows }
    val aggregatedDurations = LongArray(6)
    sessions.forEach { session ->
        for (i in 0 until 6) {
            aggregatedDurations[i] += session.activityDurationsMs[i]
        }
    }

    val startOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val todaySessions = sessions.filter { it.startTimeMs >= startOfToday }
    val todayDurationMs = todaySessions.sumOf { it.durationMs }

    val dynamicMs = aggregatedDurations[ActivityType.WALKING.index] +
        aggregatedDurations[ActivityType.WALKING_UPSTAIRS.index] +
        aggregatedDurations[ActivityType.WALKING_DOWNSTAIRS.index]
    val stationaryMs = aggregatedDurations[ActivityType.SITTING.index] +
        aggregatedDurations[ActivityType.STANDING.index] +
        aggregatedDurations[ActivityType.LAYING.index]
    val totalClassifiedMs = (dynamicMs + stationaryMs).coerceAtLeast(1L)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Analytics", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Aggregated from locally recorded Room database sessions",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ArsCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Text("Total Duration", fontSize = 12.sp, color = ArsTextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatDuration(totalDurationMs),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArsAccentCyan
                        )
                        Text("${sessions.size} sessions • $totalWindows windows", fontSize = 11.sp, color = ArsTextSecondary)
                    }
                }
                ArsCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Text("Today", fontSize = 12.sp, color = ArsTextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatDuration(todayDurationMs),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArsAccentEmerald
                        )
                        Text("${todaySessions.size} sessions today", fontSize = 11.sp, color = ArsTextSecondary)
                    }
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Text("Activity Distribution", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(14.dp))
                    ActivityDonutChart(durationsMs = aggregatedDurations)
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Text("Time Spent per Activity", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    ActivityBarChart(durationsMs = aggregatedDurations)
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Text("Movement Summary", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Dynamic Movement", fontSize = 12.sp, color = ArsTextSecondary)
                            Text(
                                text = "${formatDuration(dynamicMs)} (${(dynamicMs * 100 / totalClassifiedMs)}%)",
                                color = ArsTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        }
                        Column {
                            Text("Stationary Posture", fontSize = 12.sp, color = ArsTextSecondary)
                            Text(
                                text = "${formatDuration(stationaryMs)} (${(stationaryMs * 100 / totalClassifiedMs)}%)",
                                color = ArsTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
