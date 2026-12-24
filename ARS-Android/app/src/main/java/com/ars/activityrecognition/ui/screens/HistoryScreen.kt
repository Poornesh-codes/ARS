package com.ars.activityrecognition.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ars.activityrecognition.data.local.ActivityPredictionEntity
import com.ars.activityrecognition.data.local.RecordedSession
import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.ui.components.ActivityBarChart
import com.ars.activityrecognition.ui.components.ArsCard
import com.ars.activityrecognition.ui.components.formatDuration
import com.ars.activityrecognition.ui.theme.ArsAccentCoral
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    sessions: List<RecordedSession>,
    onDeleteSession: (Long) -> Unit,
    onLoadPredictions: suspend (Long) -> List<ActivityPredictionEntity>
) {
    val dateFmt = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()) }
    var selectedSession by remember { mutableStateOf<RecordedSession?>(null) }
    var selectedPredictions by remember { mutableStateOf<List<ActivityPredictionEntity>>(emptyList()) }

    LaunchedEffect(selectedSession) {
        selectedPredictions = selectedSession?.let { onLoadPredictions(it.id) } ?: emptyList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Session History", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Tap any session to inspect its activity breakdown",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (sessions.isEmpty()) {
            item {
                ArsCard {
                    Text(
                        text = "No recorded sessions yet. Start and stop recognition from the Home tab to save a session.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                ArsCard(
                    modifier = Modifier.clickable { selectedSession = session }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dateFmt.format(Date(session.startTimeMs)),
                                color = ArsTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Dominant: ${session.dominantActivity.displayName} • ${formatDuration(session.durationMs)}",
                                color = session.dominantActivity.color,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${session.totalWindows} classified windows",
                                color = ArsTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { onDeleteSession(session.id) }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete session",
                                tint = ArsAccentCoral
                            )
                        }
                    }
                }
            }
        }
    }

    selectedSession?.let { session ->
        AlertDialog(
            onDismissRequest = { selectedSession = null },
            title = {
                Text("Session Details", color = ArsTextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = dateFmt.format(Date(session.startTimeMs)),
                        color = ArsTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Duration: ${formatDuration(session.durationMs)} • Windows: ${session.totalWindows}",
                        color = ArsTextPrimary,
                        fontSize = 13.sp
                    )
                    ActivityBarChart(durationsMs = session.activityDurationsMs)
                    if (selectedPredictions.isNotEmpty()) {
                        val lastPred = selectedPredictions.last()
                        Text(
                            text = "Last prediction: ${ActivityType.fromIndex(lastPred.activityIndex).displayName} (${String.format("%.1f%%", lastPred.topScore * 100f)})",
                            color = ArsTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSession = null }) {
                    Text("Close")
                }
            }
        )
    }
}
