package com.example.a261109app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 1. 室外模式 (Outdoor / Warm Light Theme) - 暖色調大地色系
 *    - 主背景：#FFF8EF
 *    - 卡片背景：#FFFFFF
 *    - 次要背景：#F3E2CF
 *    - 主要文字：#24211D
 *    - 次要文字：#62584E
 *    - 主要按鈕：#8A4B16
 *    - 按鈕文字：#FFFFFF
 *    - 強調色：#D97724
 *    - 邊框：#B9A28B
 */
val SoftWarmEarthColorScheme = lightColorScheme(
    primary = OutdoorLightPrimary,
    onPrimary = OutdoorLightOnPrimary,
    primaryContainer = OutdoorLightSurfaceVariant,
    onPrimaryContainer = OutdoorLightOnBackground,
    secondary = OutdoorLightSecondary,
    onSecondary = OutdoorLightOnSecondary,
    secondaryContainer = OutdoorLightSurfaceVariant,
    onSecondaryContainer = OutdoorLightOnBackground,
    tertiary = OutdoorLightSecondary,
    onTertiary = OutdoorLightOnSecondary,
    tertiaryContainer = OutdoorLightSurfaceVariant,
    onTertiaryContainer = OutdoorLightOnBackground,
    background = OutdoorLightBackground,
    onBackground = OutdoorLightOnBackground,
    surface = OutdoorLightSurface,
    onSurface = OutdoorLightOnSurface,
    surfaceVariant = OutdoorLightSurfaceVariant,
    onSurfaceVariant = OutdoorLightOnSurfaceVariant,
    outline = OutdoorLightOutline,
    outlineVariant = OutdoorLightOutline,
    error = Color(0xFFB91C1C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

/**
 * 2. 室內模式 (Indoor / Cool Dark Theme) - 深藍灰與冷色系
 *    - 主背景：#101827
 *    - 卡片背景：#1B2638
 *    - 次要背景：#24334A
 *    - 主要文字：#F4F7FB
 *    - 次要文字：#C1CCDA
 *    - 主要按鈕：#42C7F5
 *    - 按鈕文字：#082638
 *    - 強調色：#FFC15A
 *    - 邊框：#42536B
 */
val HighContrastOutdoorColorScheme = darkColorScheme(
    primary = IndoorDarkPrimary,
    onPrimary = IndoorDarkOnPrimary,
    primaryContainer = IndoorDarkSurfaceVariant,
    onPrimaryContainer = IndoorDarkOnBackground,
    secondary = IndoorDarkSecondary,
    onSecondary = IndoorDarkOnSecondary,
    secondaryContainer = IndoorDarkSurfaceVariant,
    onSecondaryContainer = IndoorDarkOnBackground,
    tertiary = IndoorDarkSecondary,
    onTertiary = IndoorDarkOnSecondary,
    tertiaryContainer = IndoorDarkSurfaceVariant,
    onTertiaryContainer = IndoorDarkOnBackground,
    background = IndoorDarkBackground,
    onBackground = IndoorDarkOnBackground,
    surface = IndoorDarkSurface,
    onSurface = IndoorDarkOnSurface,
    surfaceVariant = IndoorDarkSurfaceVariant,
    onSurfaceVariant = IndoorDarkOnSurfaceVariant,
    outline = IndoorDarkOutline,
    outlineVariant = IndoorDarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFFFFFFFF),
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
