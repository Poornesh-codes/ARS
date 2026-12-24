package com.ars.activityrecognition.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ArsBgPrimary = Color(0xFF0B0F19)
val ArsBgCard = Color(0xFF131B2E)
val ArsBgCardElevated = Color(0xFF1B253E)
val ArsAccentCyan = Color(0xFF38BDF8)
val ArsAccentEmerald = Color(0xFF34D399)
val ArsAccentAmber = Color(0xFFFBBF24)
val ArsAccentCoral = Color(0xFFF87171)
val ArsTextPrimary = Color(0xFFF1F5F9)
val ArsTextSecondary = Color(0xFF94A3B8)
val ArsBorderSubtle = Color(0xFF23304D)

private val ArsDarkColorScheme = darkColorScheme(
    primary = ArsAccentCyan,
    onPrimary = Color(0xFF04131E),
    secondary = ArsAccentEmerald,
    onSecondary = Color(0xFF042117),
    tertiary = ArsAccentAmber,
    background = ArsBgPrimary,
    onBackground = ArsTextPrimary,
    surface = ArsBgCard,
    onSurface = ArsTextPrimary,
    surfaceVariant = ArsBgCardElevated,
    onSurfaceVariant = ArsTextSecondary,
    error = ArsAccentCoral,
    outline = ArsBorderSubtle
)

private val ArsTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = ArsTextPrimary
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = ArsTextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = ArsTextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = ArsTextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ArsTextSecondary
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = ArsTextSecondary
    )
)

@Composable
fun ArsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArsDarkColorScheme,
        typography = ArsTypography,
        content = content
    )
}
