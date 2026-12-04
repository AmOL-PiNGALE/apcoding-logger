/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:28 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.sample.model.ConsoleLogItem
import com.apcoding.logger.sample.model.LogFileInfo
import com.apcoding.logger.sample.ui.components.IconBadge
import com.apcoding.logger.sample.ui.components.SampleScreenBackground
import com.apcoding.logger.sample.ui.components.SampleTopAppBar
import com.apcoding.logger.sample.ui.components.SectionCard
import com.apcoding.logger.sample.ui.components.SectionHeader
import com.apcoding.logger.sample.ui.components.SegmentedTogglePill
import com.apcoding.logger.sample.ui.components.StatusPill
import com.apcoding.logger.sample.ui.components.TerminalLogLineText
import com.apcoding.logger.sample.ui.components.levelColor
import com.apcoding.logger.sample.ui.components.shortCode
import com.apcoding.logger.sample.ui.state.MainUiState
import com.apcoding.logger.sample.ui.theme.APCodingLoggerTheme
import com.apcoding.logger.sample.ui.theme.TerminalAccent
import com.apcoding.logger.sample.ui.theme.TerminalBorder
import com.apcoding.logger.sample.ui.theme.TerminalContainer
import com.apcoding.logger.sample.ui.theme.TerminalMuted
import com.apcoding.logger.sample.ui.theme.TerminalSurface

private const val LOG_LEVEL_GRID_COLUMNS = 3

private data class LogButtonSpec(val level: LogLevel, val symbol: String, val label: String)

private val SampleLogButtonSpecs = listOf(
    LogButtonSpec(LogLevel.VERBOSE, "V", "Verbose"),
    LogButtonSpec(LogLevel.DEBUG, "D", "Debug"),
    LogButtonSpec(LogLevel.INFO, "I", "Info"),
    LogButtonSpec(LogLevel.WARN, "W", "Warn"),
    LogButtonSpec(LogLevel.ERROR, "E", "Error"),
    LogButtonSpec(LogLevel.ASSERT, "!", "WTF")
)

@Composable
fun SampleAppScreen(
    state: MainUiState,
    snackbarHostState: SnackbarHostState,
    onLogSample: (LogLevel) -> Unit,
    onGenerateAllLogs: () -> Unit,
    onClearConsole: () -> Unit,
    onCopyConsole: () -> Unit,
    onLoggerEnabledChange: (Boolean) -> Unit,
    onToggleFileLogging: (Boolean) -> Unit,
    onSelectLogFormat: (LogFormat) -> Unit,
    onNavigateToViewLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    SampleScreenBackground(modifier = modifier) {
        Scaffold(
            topBar = {
                SampleTopAppBar(
                    titleContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BugReport,
                                contentDescription = "APCodingLogger Logo",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "APCodingLogger",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Sample Application",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More Options",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (state.isLoggerEnabled) "Pause Logger" else "Resume Logger"
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (state.isLoggerEnabled) {
                                                Icons.Default.PauseCircle
                                            } else {
                                                Icons.Default.PlayArrow
                                            },
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onLoggerEnabledChange(!state.isLoggerEnabled)
                                    }
                                )
                            }
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues)
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatusCard(state = state)

                TestLoggingCard(
                    onLogSample = onLogSample,
                    onGenerateAllLogs = onGenerateAllLogs
                )

                LiveConsoleCard(
                    consoleLogs = state.consoleLogs,
                    onCopyConsole = onCopyConsole,
                    onClearConsole = onClearConsole
                )

                LogManagementCard(
                    logFilesCount = state.logFiles.size,
                    onNavigateToViewLogs = onNavigateToViewLogs
                )

                ConfigurationCard(
                    isFileLoggingEnabled = state.isFileLoggingEnabled,
                    selectedLogFormat = state.selectedLogFormat,
                    onToggleFileLogging = onToggleFileLogging,
                    onSelectLogFormat = onSelectLogFormat
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "APCodingLogger • Log Smarter 🚀",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = APCodingLoggerTheme.colors.brandAccent,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatusCard(state: MainUiState) {
    val colors = APCodingLoggerTheme.colors
    val isActive = state.isInitialized && state.isLoggerEnabled
    val titleText = when {
        !state.isInitialized -> "Not Initialized"
        state.isLoggerEnabled -> "Initialized"
        else -> "Paused"
    }
    val subtitleText = when {
        !state.isInitialized -> "Initialize APCodingLogger to start"
        state.isLoggerEnabled -> "Debug build • Console enabled"
        else -> "Debug build • Logging paused"
    }
    val badgeText = when {
        !state.isInitialized -> "Inactive"
        state.isLoggerEnabled -> "Active"
        else -> "Paused"
    }

    SectionCard(
        containerColor = colors.tintedCardSurface,
        contentPadding = 14.dp,
        verticalSpacing = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.PauseCircle,
                contentDescription = titleText,
                tint = if (isActive) colors.statusActiveText else colors.statusPausedText,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                text = badgeText,
                textColor = if (isActive) colors.statusActiveText else colors.statusPausedText,
                backgroundColor = if (isActive) colors.statusActiveBg else colors.statusPausedBg,
                showDot = true
            )
        }
    }
}

@Composable
private fun TestLoggingCard(onLogSample: (LogLevel) -> Unit, onGenerateAllLogs: () -> Unit) {
    val colors = APCodingLoggerTheme.colors

    SectionCard {
        SectionHeader(
            icon = Icons.Default.Science,
            title = "Test Logging"
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SampleLogButtonSpecs.chunked(LOG_LEVEL_GRID_COLUMNS).forEach { rowSpecs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowSpecs.forEach { spec ->
                        LogLevelButton(
                            spec = spec,
                            modifier = Modifier.weight(1f),
                            onClick = { onLogSample(spec.level) }
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = colors.tintedCardSurface),
            border = BorderStroke(1.dp, colors.accentBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onGenerateAllLogs)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Generate All Sample Logs",
                    tint = colors.brandAccent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Generate All Sample Logs",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Logs for all levels + exception",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LogLevelButton(spec: LogButtonSpec, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val buttonColor = spec.level.levelColor()
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = buttonColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = spec.symbol,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = buttonColor,
                        fontSize = 14.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = spec.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp
                )
            )
        }
    }
}

@Composable
private fun LiveConsoleCard(consoleLogs: List<ConsoleLogItem>, onCopyConsole: () -> Unit, onClearConsole: () -> Unit) {
    val listState = rememberLazyListState()

    LaunchedEffect(consoleLogs.size) {
        if (consoleLogs.isNotEmpty()) {
            listState.animateScrollToItem(consoleLogs.lastIndex)
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TerminalContainer),
        border = BorderStroke(1.dp, TerminalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Console Output",
                        tint = TerminalAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Live Console Output",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    )
                    if (consoleLogs.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(TerminalBorder)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${consoleLogs.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TerminalAccent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }

                if (consoleLogs.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onCopyConsole,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Terminal Logs",
                                tint = TerminalMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onClearConsole,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear Terminal",
                                tint = TerminalMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TerminalSurface)
                    .padding(10.dp)
            ) {
                if (consoleLogs.isEmpty()) {
                    Text(
                        text = "> Terminal ready. Tap log level buttons above to write logs...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = TerminalMuted,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(
                            items = consoleLogs,
                            key = { it.id },
                            contentType = { "console_log" }
                        ) { item ->
                            ConsoleLogLine(item = item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleLogLine(item: ConsoleLogItem) {
    TerminalLogLineText(
        text = "[${item.timestamp}] [${item.level.shortCode()}/${item.tag}] ${item.message}",
        level = item.level
    )
}

@Composable
private fun LogManagementCard(logFilesCount: Int, onNavigateToViewLogs: () -> Unit) {
    val colors = APCodingLoggerTheme.colors

    SectionCard {
        SectionHeader(
            icon = Icons.Default.Folder,
            title = "Log Management"
        )

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = colors.tintedCardSurface),
            border = BorderStroke(1.dp, colors.cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onNavigateToViewLogs)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = "View Log Files",
                    tint = colors.brandAccent,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "View Log Files",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Browse, share and export logs",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (logFilesCount > 0) {
                    StatusPill(
                        text = "$logFilesCount",
                        textColor = colors.brandAccent,
                        backgroundColor = colors.iconContainer
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Log Files",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ConfigurationCard(
    isFileLoggingEnabled: Boolean,
    selectedLogFormat: LogFormat,
    onToggleFileLogging: (Boolean) -> Unit,
    onSelectLogFormat: (LogFormat) -> Unit
) {
    val colors = APCodingLoggerTheme.colors

    SectionCard(verticalSpacing = 12.dp) {
        SectionHeader(
            icon = Icons.Default.Settings,
            title = "Configuration"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                icon = Icons.Default.Storage,
                contentDescription = "File Logging"
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "File Logging",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Save logs locally",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = isFileLoggingEnabled,
                onCheckedChange = onToggleFileLogging,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.topBarContainer
                )
            )
        }

        HorizontalDivider(color = colors.cardBorder)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                icon = Icons.Default.Palette,
                contentDescription = "Log Format"
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Log Format",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "TXT / HTML",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SegmentedTogglePill(
                options = LogFormat.entries,
                selectedOption = selectedLogFormat,
                labelFor = { it.name },
                onSelect = onSelectLogFormat
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SampleAppScreenPreview() {
    APCodingLoggerTheme {
        SampleAppScreen(
            state = MainUiState(
                consoleLogs = listOf(
                    ConsoleLogItem(
                        id = 1L,
                        timestamp = "21:30:12.104",
                        level = LogLevel.DEBUG,
                        tag = "SampleApp",
                        message = "Debug log triggered: User clicked debug button."
                    ),
                    ConsoleLogItem(
                        id = 2L,
                        timestamp = "21:30:14.221",
                        level = LogLevel.ERROR,
                        tag = "SampleApp",
                        message = "Error log triggered: Simulated network timeout exception."
                    )
                ),
                logFiles = listOf(
                    LogFileInfo(
                        name = "APCodingLogger_01_Dec_2026.txt",
                        dateText = "Today • 8:30 PM",
                        sizeText = "248 KB",
                        format = LogFormat.TXT
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onLogSample = {},
            onGenerateAllLogs = {},
            onClearConsole = {},
            onCopyConsole = {},
            onLoggerEnabledChange = {},
            onToggleFileLogging = {},
            onSelectLogFormat = {},
            onNavigateToViewLogs = {}
        )
    }
}
