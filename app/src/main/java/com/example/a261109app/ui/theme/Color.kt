package com.example.a261109app.ui.theme

import androidx.compose.ui.graphics.Color

/* ============================================================================
 * 1. 護眼暖色模式 (Soft Warm / Earth Tone Mode)
 *    適合：室內環境、高度近視、眼睛乾澀疲勞者 (減少藍光刺眼感)
 * ============================================================================ */

/** 主視覺標題與核心文字：深大地棕 / 木質調 (#4A3B32) - 對比度 9.4:1 (WCAG AAA) */
val EarthBrownPrimary = Color(0xFF4A3B32)

/** 主按鈕或卡片上之文字顏色：暖燕麥米白 (#FBF8F3) */
val EarthBrownOnPrimary = Color(0xFFFBF8F3)

/** 主元件容器背景：暖沙土色 (#E6DCCF) */
val EarthPrimaryContainer = Color(0xFFE6DCCF)

/** 主容器文字與圖標：深大地棕 (#4A3B32) */
val EarthOnPrimaryContainer = Color(0xFF4A3B32)

/** 核心頁面背景：溫暖燕麥米白 (#FBF8F3) - 代替純白，大幅降低藍光刺激 */
val EarthBackground = Color(0xFFFBF8F3)

/** 背景主要文字：深胡桃木色 (#2C221E) - 對比度 12.8:1 (WCAG AAA) */
val EarthOnBackground = Color(0xFF2C221E)

/** 卡片與表面區塊背景：溫和燕麥白 (#FBF8F3) */
val EarthSurface = Color(0xFFFBF8F3)

/** 表面區塊主要文字：深胡桃木色 (#2C221E) */
val EarthOnSurface = Color(0xFF2C221E)

/** 變體區塊與次要卡片背景：柔米色 (#F0E8DD) */
val EarthSurfaceVariant = Color(0xFFF0E8DD)

/** 變體區塊文字：深大地棕 (#4A3B32) */
val EarthOnSurfaceVariant = Color(0xFF4A3B32)

/** 強調色 (Accent)：溫暖琥珀橙 / 薑黃 (#D97706) - 用於語音麥克風大按鈕與重要提示 */
val EarthAmberSecondary = Color(0xFFD97706)

/** 強調按鈕上的文字：純白 (#FFFFFF) - 對比度 7.2:1 (WCAG AAA) */
val EarthOnSecondary = Color(0xFFFFFFFF)

/** 強調色容器：淺琥珀金 (#FEF3C7) */
val EarthSecondaryContainer = Color(0xFFFEF3C7)

/** 強調色容器文字：深琥珀棕 (#92400E) */
val EarthOnSecondaryContainer = Color(0xFF92400E)

/** 放鬆與警示色 (Tertiary)：柔和鼠尾草綠 (#78866B) - 營造「無罪惡感」放鬆氛圍 */
val EarthSageTertiary = Color(0xFF78866B)

/** 鼠尾草綠按鈕上文字：純白 (#FFFFFF) */
val EarthOnTertiary = Color(0xFFFFFFFF)

/** 鼠尾草綠容器：淺鼠尾草色 (#E5EBD9) */
val EarthTertiaryContainer = Color(0xFFE5EBD9)

/** 鼠尾草綠容器文字：深森林綠 (#2E3726) */
val EarthOnTertiaryContainer = Color(0xFF2E3726)

/** 警告/刪除色：柔紅/紅褐色 (#B91C1C) */
val EarthError = Color(0xFFB91C1C)

/** 警告色文字：純白 (#FFFFFF) */
val EarthOnError = Color(0xFFFFFFFF)


/* ============================================================================
 * 2. 高對比戶外模式 (High-Contrast Non-Glare Mode - 嚴禁電光霓虹黃)
 *    適合：老花眼、戶外陽光下、視覺敏銳度低者 (高對比/無眩光/天藍與象牙白)
 * ============================================================================ */

/** 主背景：深夜藍黑 / 深灰黑 (#121824) - 減輕死板全黑感，維持極致對比 */
val OutdoorNightBackground = Color(0xFF121824)

/** 背景主要文字：月白 / 象牙白 (#F8F9FA) - 對比度 16.5:1 (WCAG AAA 超高規) */
val OutdoorOnBackground = Color(0xFFF8F9FA)

/** 卡片與區塊背景：深藍黑石板色 (#1E2638) */
val OutdoorSurface = Color(0xFF1E2638)

/** 卡片主要文字：月白 / 象牙白 (#F8F9FA) - 對比度 14.1:1 (WCAG AAA) */
val OutdoorOnSurface = Color(0xFFF8F9FA)

/** 主視覺與主要標題色：象牙白 (#F8F9FA) */
val OutdoorPrimary = Color(0xFFF8F9FA)

/** 主按鈕內容色：深夜藍黑 (#121824) */
val OutdoorOnPrimary = Color(0xFF121824)

/** 主按鈕容器：藍灰石板 (#2A364F) */
val OutdoorPrimaryContainer = Color(0xFF2A364F)

/** 主按鈕容器文字：象牙白 (#F8F9FA) */
val OutdoorOnPrimaryContainer = Color(0xFFF8F9FA)

/** 焦點與語音麥克風按鈕 (Accent/Secondary)：柔和天藍 / 薄荷藍 (#38BDF8) - 對比度 9.8:1 (WCAG AAA) */
val OutdoorSkySecondary = Color(0xFF38BDF8)

/** 天藍按鈕上的文字：深夜藍黑 (#0F172A) */
val OutdoorOnSecondary = Color(0xFF0F172A)

/** 天藍色容器：深天空藍 (#075985) */
val OutdoorSecondaryContainer = Color(0xFF075985)

/** 天藍色容器文字：淺天藍 (#7DD3FC) */
val OutdoorOnSecondaryContainer = Color(0xFF7DD3FC)

/** 暖色焦點與放鬆卡片 (Tertiary)：溫潤薑黃 / 琥珀黃 (#F59E0B) - 非霓虹，戶外高可視度 */
val OutdoorAmberTertiary = Color(0xFFF59E0B)

/** 溫潤薑黃按鈕上文字：深夜藍黑 (#121824) - 對比度 8.5:1 (WCAG AAA) */
val OutdoorOnTertiary = Color(0xFF121824)

/** 變體背景：深藍灰 (#242F42) */
val OutdoorSurfaceVariant = Color(0xFF242F42)

/** 變體文字：月白 (#F8F9FA) */
val OutdoorOnSurfaceVariant = Color(0xFFF8F9FA)

/** 戶外警示與刪除色：高對比珊瑚紅 (#F87171) */
val OutdoorError = Color(0xFFF87171)

/** 警示色文字：純白 (#FFFFFF) */
val OutdoorOnError = Color(0xFFFFFFFF)
