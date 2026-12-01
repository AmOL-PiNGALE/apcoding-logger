/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:26 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val topBarContainer: Color,
    val brandAccent: Color,
    val tintedCardSurface: Color,
    val iconContainer: Color,
    val cardBorder: Color,
    val accentBorder: Color,
    val footerWave: Color,
    val statusActiveText: Color,
    val statusActiveBg: Color,
    val statusPausedText: Color,
    val statusPausedBg: Color
)

private val LightAppColors = AppColors(
    topBarContainer = HeaderPurple,
    brandAccent = HeaderPurple,
    tintedCardSurface = LightSurfaceTinted,
    iconContainer = LightIconContainer,
    cardBorder = LightCardBorder,
    accentBorder = LightAccentBorder,
    footerWave = SoftPurpleWave,
    statusActiveText = StatusActiveGreen,
    statusActiveBg = StatusActiveBgLight,
    statusPausedText = StatusPausedRed,
    statusPausedBg = StatusPausedBgLight
)

private val DarkAppColors = AppColors(
    topBarContainer = HeaderPurple,
    brandAccent = DarkPrimary,
    tintedCardSurface = DarkSurfaceTinted,
    iconContainer = DarkIconContainer,
    cardBorder = DarkCardBorder,
    accentBorder = DarkAccentBorder,
    footerWave = SoftPurpleWaveDark,
    statusActiveText = Color(0xFF81C784),
    statusActiveBg = StatusActiveBgDark,
    statusPausedText = Color(0xFFEF9A9A),
    statusPausedBg = StatusPausedBgDark
)

private val LocalAppColors = staticCompositionLocalOf { LightAppColors }

private val LightColorScheme = lightColorScheme(
    primary = HeaderPurple,
    secondary = PurpleAccent,
    tertiary = StatusActiveGreen,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceTinted,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onSurfaceVariant = LightTextSecondary,
    outlineVariant = LightCardBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    secondary = Color(0xFFCCC2DC),
    tertiary = Color(0xFF81C784),
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceTinted,
    onPrimary = Color(0xFF381E72),
    onSecondary = Color(0xFF332D41),
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    outlineVariant = DarkCardBorder
)

object APCodingLoggerTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current
}

@Composable
fun APCodingLoggerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) DarkAppColors else LightAppColors

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
