package com.ars.activityrecognition.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.ui.theme.ArsBgCard
import com.ars.activityrecognition.ui.theme.ArsBorderSubtle
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary
import kotlin.math.max

@Composable
fun ArsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(ArsBgCard, Color(0xFF0F1627))
                )
            )
            .border(1.dp, ArsBorderSubtle, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

/**
 * Multi-axis real-time sensor waveform chart (X, Y, Z).
 */
@Composable
fun SensorWaveformChart(
    samples: List<FloatArray>,
    maxRange: Float,
    modifier: Modifier = Modifier
) {
    val xColor = Color(0xFF38BDF8)
    val yColor = Color(0xFF34D399)
    val zColor = Color(0xFFFBBF24)

    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AxisLegend("X", xColor)
            AxisLegend("Y", yColor)
            AxisLegend("Z", zColor)
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF090D16))
        ) {
            val midY = size.height / 2f
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.5f
            )

            if (samples.size < 2) return@Canvas

            val colors = listOf(xColor, yColor, zColor)
            val stepX = size.width / (samples.size - 1).coerceAtLeast(1)

            for (axis in 0..2) {
                val path = Path()
                samples.forEachIndexed { idx, frame ->
                    val x = idx * stepX
                    val normalized = (frame[axis] / maxRange).coerceIn(-1f, 1f)
                    val y = midY - normalized * (size.height * 0.44f)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = colors[axis],
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun AxisLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(text = label, color = ArsTextSecondary, fontSize = 12.sp)
    }
}

/**
 * Donut chart showing activity distribution across the six UCI HAR classes.
 */
@Composable
fun ActivityDonutChart(
    durationsMs: LongArray,
    modifier: Modifier = Modifier
) {
    val total = durationsMs.sum().coerceAtLeast(1L)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(136.dp)) {
            val strokeWidth = 24.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val arcSize = Size(diameter, diameter)

            if (durationsMs.sum() == 0L) {
                drawArc(
                    color = Color(0xFF1E293B),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
            } else {
                var startAngle = -90f
                ActivityType.entries.forEach { activity ->
                    val fraction = durationsMs[activity.index].toFloat() / total.toFloat()
                    val sweep = fraction * 360f
                    if (sweep > 0.5f) {
                        drawArc(
                            color = activity.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )
                    }
                    startAngle += sweep
                }
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ActivityType.entries.forEach { activity ->
                val pct = if (durationsMs.sum() > 0L) {
                    (durationsMs[activity.index] * 100f / total).toInt()
                } else 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(activity.color)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = activity.displayName,
                            color = ArsTextPrimary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "$pct%",
                        color = ArsTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Horizontal bar chart for activity durations.
 */
@Composable
fun ActivityBarChart(
    durationsMs: LongArray,
    modifier: Modifier = Modifier
) {
    val maxVal = max(1L, durationsMs.maxOrNull() ?: 1L)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActivityType.entries.forEach { activity ->
            val value = durationsMs[activity.index]
            val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = activity.displayName, color = ArsTextPrimary, fontSize = 13.sp)
                    Text(
                        text = formatDuration(value),
                        color = ArsTextSecondary,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(activity.color)
                    )
                }
            }
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%02d:%02d", m, s)
}
