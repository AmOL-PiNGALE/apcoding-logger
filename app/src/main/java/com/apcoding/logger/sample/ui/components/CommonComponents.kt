/*
 * Created by AmOL-PiNGALE on 01/12/26, 9:44 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apcoding.logger.sample.ui.theme.APCodingLoggerTheme

/**
 * Shared screen background with subtle bottom decorative wave matching the design mockup.
 */
@Suppress("MagicNumber")
@Composable
fun SampleScreenBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val waveColor = APCodingLoggerTheme.colors.footerWave

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .drawWithCache {
                val width = size.width
                val height = size.height
                val waveTop = height * 0.84f
                val primaryWave = Path().apply {
                    moveTo(0f, waveTop + height * 0.03f)
                    cubicTo(
                        width * 0.25f,
                        waveTop - height * 0.035f,
                        width * 0.62f,
                        waveTop + height * 0.055f,
                        width,
                        waveTop - height * 0.015f
                    )
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                val secondaryWave = Path().apply {
                    moveTo(0f, waveTop + height * 0.06f)
                    cubicTo(
                        width * 0.35f,
                        waveTop + height * 0.01f,
                        width * 0.70f,
                        waveTop - height * 0.025f,
                        width,
                        waveTop + height * 0.035f
                    )
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }
                onDrawBehind {
                    drawPath(path = primaryWave, color = waveColor.copy(alpha = 0.65f))
                    drawPath(path = secondaryWave, color = waveColor.copy(alpha = 0.95f))
                }
            }
    ) {
        content()
    }
}

/**
 * Standardized purple TopAppBar used across all sample app screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleTopAppBar(
    titleContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = titleContent,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = APCodingLoggerTheme.colors.topBarContainer,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        modifier = modifier
    )
}

/**
 * Standardized rounded section card with consistent border, elevation, and spacing.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = APCodingLoggerTheme.colors.cardBorder,
    contentPadding: Dp = 16.dp,
    verticalSpacing: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            content = content
        )
    }
}

/**
 * Standardized section title row with tinted icon and bold label.
 */
@Composable
fun SectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    iconTint: Color = APCodingLoggerTheme.colors.brandAccent
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Rounded square icon container used in configuration rows and log file cards.
 */
@Composable
fun IconBadge(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    containerColor: Color = APCodingLoggerTheme.colors.iconContainer,
    iconTint: Color = APCodingLoggerTheme.colors.brandAccent
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Pill badge used for active/paused status, file count, and file format indicators.
 */
@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(textColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            )
        }
    }
}

/**
 * Reusable segmented toggle pill (e.g., TXT / HTML format switcher).
 */
@Composable
fun <T> SegmentedTogglePill(
    options: List<T>,
    selectedOption: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = APCodingLoggerTheme.colors
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.iconContainer),
        border = BorderStroke(1.dp, colors.accentBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) colors.topBarContainer else Color.Transparent
                        )
                        .clickable { onSelect(option) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(option),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else colors.brandAccent,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}
