package com.example.a261109app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 1. 護眼暖色模式 (Soft Warm / Earth Tone Mode)
 * - 適用：室內、高度近視與眼睛易疲勞者
 * - 配色：暖大地棕、溫暖燕麥米白背景、琥珀橙麥克風、鼠尾草綠放鬆卡片
 */
val SoftWarmEarthColorScheme = lightColorScheme(
    primary = EarthBrownPrimary,
    onPrimary = EarthBrownOnPrimary,
    primaryContainer = EarthPrimaryContainer,
    onPrimaryContainer = EarthOnPrimaryContainer,
    secondary = EarthAmberSecondary,
    onSecondary = EarthOnSecondary,
    secondaryContainer = EarthSecondaryContainer,
    onSecondaryContainer = EarthOnSecondaryContainer,
    tertiary = EarthSageTertiary,
    onTertiary = EarthOnTertiary,
    tertiaryContainer = EarthTertiaryContainer,
    onTertiaryContainer = EarthOnTertiaryContainer,
    background = EarthBackground,
    onBackground = EarthOnBackground,
    surface = EarthSurface,
    onSurface = EarthOnSurface,
    surfaceVariant = EarthSurfaceVariant,
    onSurfaceVariant = EarthOnSurfaceVariant,
    outline = Color(0xFF8D7A6E),
    outlineVariant = Color(0xFFD6C7B8),
    error = EarthError,
    onError = EarthOnError,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

/**
 * 2. 高對比戶外模式 (High-Contrast Non-Glare Outdoor Mode)
 * - 適用：老花眼、戶外陽光下、低視力者 (嚴禁刺眼電光黃)
 * - 配色：深夜藍黑(#121824)背景、象牙白(#F8F9FA)標題、柔和天藍(#38BDF8)與溫潤薑黃(#F59E0B)
 */
val HighContrastOutdoorColorScheme = darkColorScheme(
    primary = OutdoorPrimary,
    onPrimary = OutdoorOnPrimary,
    primaryContainer = OutdoorPrimaryContainer,
    onPrimaryContainer = OutdoorOnPrimaryContainer,
    secondary = OutdoorSkySecondary,
    onSecondary = OutdoorOnSecondary,
    secondaryContainer = OutdoorSecondaryContainer,
    onSecondaryContainer = OutdoorOnSecondaryContainer,
    tertiary = OutdoorAmberTertiary,
    onTertiary = OutdoorOnTertiary,
    background = OutdoorNightBackground,
    onBackground = OutdoorOnBackground,
    surface = OutdoorSurface,
    onSurface = OutdoorOnSurface,
    surfaceVariant = OutdoorSurfaceVariant,
    onSurfaceVariant = OutdoorOnSurfaceVariant,
    outline = OutdoorSkySecondary,
    outlineVariant = Color(0xFF2A364F),
    error = OutdoorError,
    onError = OutdoorOnError,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFCA5A5)
)

@Composable
fun AccessibleAppTheme(
    isHighContrastOutdoorMode: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isHighContrastOutdoorMode) {
        HighContrastOutdoorColorScheme
    } else {
        SoftWarmEarthColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun _261109appTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    AccessibleAppTheme(
        isHighContrastOutdoorMode = darkTheme,
        content = content
    )
}
