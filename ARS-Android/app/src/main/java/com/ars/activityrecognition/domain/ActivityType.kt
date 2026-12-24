package com.ars.activityrecognition.domain

import androidx.compose.ui.graphics.Color

/**
 * Six UCI HAR activity classes in the exact 0-indexed order used by `cnn_normalized.keras`.
 */
enum class ActivityType(
    val index: Int,
    val label: String,
    val displayName: String,
    val category: String,
    val color: Color,
    val description: String
) {
    WALKING(
        index = 0,
        label = "WALKING",
        displayName = "Walking",
        category = "Dynamic",
        color = Color(0xFF38BDF8),
        description = "Steady level-ground walking motion"
    ),
    WALKING_UPSTAIRS(
        index = 1,
        label = "WALKING_UPSTAIRS",
        displayName = "Walking Upstairs",
        category = "Dynamic",
        color = Color(0xFF34D399),
        description = "Ascending stairs with rhythmic vertical impulse"
    ),
    WALKING_DOWNSTAIRS(
        index = 2,
        label = "WALKING_DOWNSTAIRS",
        displayName = "Walking Downstairs",
        category = "Dynamic",
        color = Color(0xFFFBBF24),
        description = "Descending stairs with sharper heel-strike peaks"
    ),
    SITTING(
        index = 3,
        label = "SITTING",
        displayName = "Sitting",
        category = "Stationary",
        color = Color(0xFFA78BFA),
        description = "Seated posture with minimal body acceleration"
    ),
    STANDING(
        index = 4,
        label = "STANDING",
        displayName = "Standing",
        category = "Stationary",
        color = Color(0xFFF472B6),
        description = "Upright stationary posture"
    ),
    LAYING(
        index = 5,
        label = "LAYING",
        displayName = "Laying",
        category = "Stationary",
        color = Color(0xFF60A5FA),
        description = "Horizontal resting posture"
    );

    companion object {
        fun fromIndex(index: Int): ActivityType =
            entries.getOrElse(index) { STANDING }
    }
}
