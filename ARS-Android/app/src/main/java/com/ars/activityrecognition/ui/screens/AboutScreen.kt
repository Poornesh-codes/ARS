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
import com.ars.activityrecognition.ui.components.ArsCard
import com.ars.activityrecognition.ui.theme.ArsAccentCyan
import com.ars.activityrecognition.ui.theme.ArsAccentEmerald
import com.ars.activityrecognition.ui.theme.ArsTextPrimary
import com.ars.activityrecognition.ui.theme.ArsTextSecondary

@Composable
fun AboutScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "About ARS", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Activity Recognition System — Academic Skill Lab Project",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            ArsCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Project Overview", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "ARS classifies six human physical activities completely offline using smartphone accelerometer and gyroscope sensors paired with a TensorFlow Lite 1D CNN converted from the original ARS Keras model.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            ArsCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("UCI HAR Dataset", style = MaterialTheme.typography.titleMedium)
                    InfoRow("Volunteers", "30 subjects (21 train / 9 test)")
                    InfoRow("Total Windows", "10,299 (7,352 train / 2,947 test)")
                    InfoRow("Sampling Rate", "50 Hz (128 readings = 2.56 s)")
                    InfoRow("CNN Input Tensor", "[1, 128, 9] float32")
                    InfoRow("Channels", "body_acc(XYZ), body_gyro(XYZ), total_acc(XYZ)")
                }
            }
        }

        item {
            ArsCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Model Evaluation Results (UCI HAR)", style = MaterialTheme.typography.titleMedium)
                    InfoRow("Random Forest (28 features)", "72.51%")
                    InfoRow("Random Forest (561 features)", "92.57% – 92.60%")
                    InfoRow("1D CNN (Raw 128x9)", "92.43%")
                    InfoRow("1D CNN (Normalized 128x9) ★", "92.87% (TFLite: 92.57%)")
                    InfoRow("SVM / Tuned SVM (561)", "95.22% / 95.62%")
                    InfoRow("Logistic Regression (561)", "95.49%")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "★ Deployed on-device: cnn_normalized.tflite (220 KB). Real-world smartphone accuracy depends on device orientation relative to UCI HAR's waist-mounted setup.",
                        fontSize = 11.sp,
                        color = ArsAccentCyan
                    )
                }
            }
        }

        item {
            ArsCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Six Activity Classes", style = MaterialTheme.typography.titleMedium)
                    ActivityType.entries.forEach { act ->
                        InfoRow(act.displayName, act.category)
                    }
                }
            }
        }

        item {
            ArsCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Technology Stack", style = MaterialTheme.typography.titleMedium)
                    InfoRow("Language & UI", "Kotlin • Jetpack Compose • Material 3")
                    InfoRow("Sensors", "Android SensorManager (50 Hz)")
                    InfoRow("ML Runtime", "TensorFlow Lite 2.16.1 (Offline)")
                    InfoRow("Persistence", "Room SQLite Database")
                    InfoRow("Preprocessing", "m/s²→g, 0.3 Hz gravity sep, Z-score")
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = ArsTextSecondary, fontSize = 13.sp)
        Text(
            text = value,
            color = ArsTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
