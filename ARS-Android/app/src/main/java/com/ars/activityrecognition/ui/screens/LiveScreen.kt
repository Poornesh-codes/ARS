package com.ars.activityrecognition.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.ui.ArsUiState
import com.ars.activityrecognition.ui.components.ArsCard
import com.ars.activityrecognition.ui.components.SensorWaveformChart
import com.ars.activityrecognition.ui.theme.ArsAccentCyan
import com.ars.activityrecognition.ui.theme.ArsAccentEmerald
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveScreen(uiState: ArsUiState) {
    val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Live Recognition", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "50 Hz IMU stream -> 128x9 UCI HAR window -> TFLite CNN",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            ArsCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sensor Collection Status", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = uiState.status.label,
                            color = ArsAccentCyan,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = buildString {
                            append("Accelerometer: ${if (uiState.sensorAvailability.hasAccelerometer) "OK" else "Missing"}  •  ")
                            append("Gyroscope: ${if (uiState.sensorAvailability.hasGyroscope) "OK" else "Missing"}  •  ")
                            append("LinearAcc: ${if (uiState.sensorAvailability.hasLinearAcceleration) "HW" else "0.3Hz IIR"}")
                        },
                        fontSize = 12.sp,
                        color = ArsTextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Prediction: ${uiState.currentActivity?.displayName ?: "Waiting for 128 samples (${uiState.bufferProgress}/128)"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = uiState.currentActivity?.color ?: ArsTextPrimary
                    )
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Text("Accelerometer (m/s²)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AxisValue("X", uiState.accX)
                        AxisValue("Y", uiState.accY)
                        AxisValue("Z", uiState.accZ)
                    }
                    Spacer(Modifier.height(10.dp))
                    SensorWaveformChart(samples = uiState.accHistory, maxRange = 20f)
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Text("Gyroscope (rad/s)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AxisValue("X", uiState.gyroX)
                        AxisValue("Y", uiState.gyroY)
                        AxisValue("Z", uiState.gyroZ)
                    }
                    Spacer(Modifier.height(10.dp))
                    SensorWaveformChart(samples = uiState.gyroHistory, maxRange = 6f)
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Text(
                        "Class Output Scores (Uncalibrated Softmax)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    ActivityType.entries.forEach { activity ->
                        val score = uiState.allScores.getOrElse(activity.index) { 0f }
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(activity.displayName, color = ArsTextPrimary, fontSize = 13.sp)
                                Text(
                                    text = String.format("%.1f%%", score * 100f),
                                    color = ArsTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF1E293B))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(score.coerceIn(0f, 1f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(activity.color)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Recent Prediction Timeline", style = MaterialTheme.typography.titleMedium)
        }

        if (uiState.recentPredictions.isEmpty()) {
            item {
                ArsCard {
                    Text(
                        text = "No predictions yet. Start recognition on the Home tab to stream live sensor windows.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(uiState.recentPredictions) { item ->
                ArsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(item.activity.color)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = item.activity.displayName,
                                    color = ArsTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${timeFormatter.format(Date(item.timestampMs))} • ${String.format("%.1f", item.inferenceTimeMs)} ms",
                                    color = ArsTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Text(
                            text = String.format("%.1f%%", item.topScore * 100f),
                            color = ArsAccentEmerald,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AxisValue(axis: String, value: Float) {
    Text(
        text = String.format("%s: %+.2f", axis, value),
        color = ArsTextPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium
    )
}
