package com.ars.activityrecognition.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.ui.ArsUiState
import com.ars.activityrecognition.ui.RecognitionStatus
import com.ars.activityrecognition.ui.components.ArsCard
import com.ars.activityrecognition.ui.components.formatDuration
import com.ars.activityrecognition.ui.theme.ArsAccentAmber
import com.ars.activityrecognition.ui.theme.ArsAccentCoral
import com.ars.activityrecognition.ui.theme.ArsAccentCyan
import com.ars.activityrecognition.ui.theme.ArsAccentEmerald
import com.ars.activityrecognition.ui.theme.ArsBgCardElevated
import com.ars.activityrecognition.ui.theme.ArsBorderSubtle
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary

@Composable
fun HomeScreen(
    uiState: ArsUiState,
    totalSessionsCount: Int,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val isRunning = uiState.status == RecognitionStatus.ACTIVE ||
        uiState.status == RecognitionStatus.BUFFERING
    val activeColor by animateColorAsState(
        targetValue = uiState.currentActivity?.color ?: ArsAccentCyan,
        label = "activityColor"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ARS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ArsTextPrimary
                    )
                    Text(
                        text = "Activity Recognition System",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                StatusBadge(uiState.status)
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                activeColor.copy(alpha = 0.22f),
                                Color(0xFF131B2E)
                            )
                        )
                    )
                    .border(1.dp, activeColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CURRENT ACTIVITY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = activeColor
                        )
                        if (uiState.inferenceTimeMs > 0f) {
                            Text(
                                text = String.format("%.1f ms TFLite", uiState.inferenceTimeMs),
                                fontSize = 11.sp,
                                color = ArsTextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(activeColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsWalk,
                                contentDescription = null,
                                tint = activeColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = uiState.currentActivity?.displayName ?: "Ready to Detect",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArsTextPrimary
                            )
                            Text(
                                text = uiState.currentActivity?.description
                                    ?: "Press Start Recognition to begin 50 Hz sensor capture",
                                fontSize = 13.sp,
                                color = ArsTextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricTile(
                            label = "Session Duration",
                            value = formatDuration(uiState.sessionDurationMs)
                        )
                        MetricTile(
                            label = "Model Score (Softmax)",
                            value = if (uiState.currentActivity != null)
                                String.format("%.1f%%", uiState.topScore * 100f)
                            else "--"
                        )
                        MetricTile(
                            label = "Window Buffer",
                            value = "${uiState.bufferProgress}/128"
                        )
                    }

                    if (uiState.status == RecognitionStatus.BUFFERING) {
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (uiState.bufferProgress / 128f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ArsAccentCyan,
                            trackColor = Color(0xFF1E293B)
                        )
                    }

                    uiState.errorMessage?.let { err ->
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = err,
                            color = ArsAccentCoral,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onStartClick,
                    enabled = !isRunning,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArsAccentEmerald,
                        contentColor = Color(0xFF042117),
                        disabledContainerColor = ArsBgCardElevated,
                        disabledContentColor = ArsTextSecondary
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Start Recognition", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onStopClick,
                    enabled = isRunning,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ArsAccentCoral,
                        disabledContentColor = ArsTextSecondary
                    )
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Stop", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            ArsCard {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Supported Activity Classes (6)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Sensors,
                                contentDescription = null,
                                tint = if (uiState.sensorAvailability.isSupported)
                                    ArsAccentEmerald else ArsAccentCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (uiState.sensorAvailability.isSupported)
                                    "IMU Ready" else "Sensor Missing",
                                fontSize = 12.sp,
                                color = ArsTextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActivityType.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { activity ->
                                    val isActive = uiState.currentActivity == activity
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isActive) activity.color.copy(alpha = 0.2f)
                                                else ArsBgCardElevated
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isActive) activity.color else ArsBorderSubtle,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(activity.color)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = activity.displayName,
                                                    color = ArsTextPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = activity.category,
                                                    color = ArsTextSecondary,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickNavCard(
                    title = "Analytics",
                    subtitle = "Activity charts & stats",
                    icon = Icons.Rounded.Analytics,
                    accent = ArsAccentCyan,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToAnalytics
                )
                QuickNavCard(
                    title = "History",
                    subtitle = "$totalSessionsCount saved sessions",
                    icon = Icons.Rounded.History,
                    accent = ArsAccentAmber,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToHistory
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(status: RecognitionStatus) {
    val color = when (status) {
        RecognitionStatus.ACTIVE -> ArsAccentEmerald
        RecognitionStatus.BUFFERING -> ArsAccentCyan
        RecognitionStatus.IDLE -> ArsTextSecondary
        RecognitionStatus.SENSOR_UNAVAILABLE, RecognitionStatus.ERROR -> ArsAccentCoral
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = status.label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 11.sp, color = ArsTextSecondary)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = ArsTextPrimary
        )
    }
}

@Composable
private fun QuickNavCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ArsBgCardElevated)
            .border(1.dp, ArsBorderSubtle, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(text = title, color = ArsTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(text = subtitle, color = ArsTextSecondary, fontSize = 12.sp)
        }
    }
}
