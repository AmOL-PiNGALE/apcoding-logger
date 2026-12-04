/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:29 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.sample.model.LogFileInfo
import com.apcoding.logger.sample.model.LogSortOrder
import com.apcoding.logger.sample.ui.components.IconBadge
import com.apcoding.logger.sample.ui.components.SampleScreenBackground
import com.apcoding.logger.sample.ui.components.SampleTopAppBar
import com.apcoding.logger.sample.ui.components.SectionCard
import com.apcoding.logger.sample.ui.components.SectionHeader
import com.apcoding.logger.sample.ui.components.StatusPill
import com.apcoding.logger.sample.ui.components.TerminalLogLineText
import com.apcoding.logger.sample.ui.components.parseLogContent
import com.apcoding.logger.sample.ui.state.LogViewerState
import com.apcoding.logger.sample.ui.state.MainUiState
import com.apcoding.logger.sample.ui.theme.APCodingLoggerTheme
import com.apcoding.logger.sample.ui.theme.TerminalBorder
import com.apcoding.logger.sample.ui.theme.TerminalContainer
import com.apcoding.logger.sample.ui.theme.TerminalMuted
import com.apcoding.logger.sample.ui.theme.TerminalSurface

@Composable
fun ViewLogFilesScreen(
    state: MainUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onSelectSortOrder: (LogSortOrder) -> Unit,
    onViewFile: (LogFileInfo) -> Unit,
    onShareFile: (LogFileInfo) -> Unit,
    onDeleteFile: (LogFileInfo) -> Unit,
    onShareAll: () -> Unit,
    onExportZip: () -> Unit,
    onClearAll: () -> Unit,
    onDismissViewer: () -> Unit,
    onCopyViewerContent: () -> Unit,
    modifier: Modifier = Modifier
) {
    var topMenuExpanded by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    SampleScreenBackground(modifier = modifier) {
        Scaffold(
            topBar = {
                SampleTopAppBar(
                    titleContent = {
                        Text(
                            text = "View Log Files",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { topMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More Options",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = topMenuExpanded,
                                onDismissRequest = { topMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Refresh") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        onRefresh()
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (state.sortOrder == LogSortOrder.NEWEST_FIRST) {
                                                "Sort by Name (A-Z)"
                                            } else {
                                                "Sort by Newest First"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        val nextOrder = if (state.sortOrder == LogSortOrder.NEWEST_FIRST) {
                                            LogSortOrder.NAME_ASC
                                        } else {
                                            LogSortOrder.NEWEST_FIRST
                                        }
                                        onSelectSortOrder(nextOrder)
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = paddingValues.calculateTopPadding() + 12.dp,
                    bottom = paddingValues.calculateBottomPadding() + 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header", contentType = "header") {
                    AvailableLogsHeader(fileCount = state.logFiles.size)
                }

                if (state.logFiles.isEmpty()) {
                    item(key = "empty_state", contentType = "empty_state") {
                        EmptyLogFilesCard()
                    }
                } else {
                    items(
                        items = state.logFiles,
                        key = { it.name },
                        contentType = { "log_file" }
                    ) { file ->
                        LogFileCard(
                            file = file,
                            onView = { onViewFile(file) },
                            onShare = { onShareFile(file) },
                            onDelete = { onDeleteFile(file) }
                        )
                    }
                }

                item(key = "bulk_actions", contentType = "bulk_actions") {
                    BulkActionsCard(
                        hasFiles = state.logFiles.isNotEmpty(),
                        isExporting = state.isExporting,
                        onShareAll = onShareAll,
                        onExportZip = onExportZip,
                        onClearAll = { showClearAllDialog = true }
                    )
                }
            }
        }
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = { Text("Clear All Logs?") },
            text = {
                Text(
                    "This will permanently delete all ${state.logFiles.size} saved log " +
                        "${if (state.logFiles.size == 1) "file" else "files"}."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearAllDialog = false
                        onClearAll()
                    }
                ) {
                    Text("Clear All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    state.viewerState?.let { viewer ->
        LogFileViewerDialog(
            viewerState = viewer,
            onCopy = onCopyViewerContent,
            onDismiss = onDismissViewer
        )
    }
}

@Composable
private fun AvailableLogsHeader(fileCount: Int) {
    val colors = APCodingLoggerTheme.colors
    val countLabel = "$fileCount ${if (fileCount == 1) "file" else "files"}"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Available Logs",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        StatusPill(
            text = countLabel,
            textColor = colors.brandAccent,
            backgroundColor = colors.iconContainer
        )
    }
}

@Composable
private fun EmptyLogFilesCard() {
    SectionCard(contentPadding = 24.dp, verticalSpacing = 6.dp) {
        Text(
            text = "No log files found",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Enable File Logging and tap any log button on the home screen to create local log files.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LogFileCard(file: LogFileInfo, onView: () -> Unit, onShare: () -> Unit, onDelete: () -> Unit) {
    val colors = APCodingLoggerTheme.colors
    var itemMenuExpanded by remember { mutableStateOf(false) }

    SectionCard(contentPadding = 14.dp, verticalSpacing = 10.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            IconBadge(
                icon = Icons.AutoMirrored.Filled.InsertDriveFile,
                contentDescription = "Log File",
                size = 42.dp,
                iconSize = 24.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${file.dateText} • ${file.sizeText}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatusPill(
                    text = file.format.name,
                    textColor = colors.statusActiveText,
                    backgroundColor = colors.statusActiveBg
                )
            }
            Box {
                IconButton(
                    onClick = { itemMenuExpanded = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "File Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = itemMenuExpanded,
                    onDismissRequest = { itemMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("View") },
                        leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null) },
                        onClick = {
                            itemMenuExpanded = false
                            onView()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Share") },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = {
                            itemMenuExpanded = false
                            onShare()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                        onClick = {
                            itemMenuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = colors.cardBorder)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileCardAction(
                icon = Icons.Default.Visibility,
                label = "View",
                onClick = onView
            )
            FileCardAction(
                icon = Icons.Default.Share,
                label = "Share",
                onClick = onShare
            )
            FileCardAction(
                icon = Icons.Default.Delete,
                label = "Delete",
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun FileCardAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val accent = APCodingLoggerTheme.colors.brandAccent
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun BulkActionsCard(
    hasFiles: Boolean,
    isExporting: Boolean,
    onShareAll: () -> Unit,
    onExportZip: () -> Unit,
    onClearAll: () -> Unit
) {
    val colors = APCodingLoggerTheme.colors
    val buttonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = colors.brandAccent,
        disabledContentColor = colors.brandAccent.copy(alpha = 0.4f)
    )
    val buttonBorder = BorderStroke(
        1.dp,
        if (hasFiles) colors.accentBorder else colors.cardBorder
    )

    SectionCard(containerColor = colors.tintedCardSurface) {
        SectionHeader(
            icon = Icons.Default.FlashOn,
            title = "Bulk Actions"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onShareAll,
                enabled = hasFiles && !isExporting,
                shape = RoundedCornerShape(12.dp),
                colors = buttonColors,
                border = buttonBorder,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share All",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Share All",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onExportZip,
                enabled = hasFiles && !isExporting,
                shape = RoundedCornerShape(12.dp),
                colors = buttonColors,
                border = buttonBorder,
                modifier = Modifier.weight(1f)
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.brandAccent
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Archive,
                        contentDescription = "Export ZIP",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isExporting) "Zipping…" else "Export ZIP",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedButton(
            onClick = onClearAll,
            enabled = hasFiles && !isExporting,
            shape = RoundedCornerShape(12.dp),
            colors = buttonColors,
            border = buttonBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Clear All Logs",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Clear All Logs",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LogFileViewerDialog(viewerState: LogViewerState, onCopy: () -> Unit, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LogFileViewerCard(
            viewerState = viewerState,
            onCopy = onCopy,
            onDismiss = onDismiss,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
        )
    }
}

@Composable
private fun LogFileViewerCard(
    viewerState: LogViewerState,
    onCopy: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedLines = remember(viewerState.content, viewerState.format) {
        parseLogContent(viewerState.content, viewerState.format)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TerminalContainer,
        border = BorderStroke(1.dp, TerminalBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = viewerState.fileName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (viewerState.isTruncated) {
                        Text(
                            text = "Showing most recent 256 KB",
                            style = MaterialTheme.typography.labelSmall,
                            color = TerminalMuted
                        )
                    }
                }
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Content",
                        tint = Color.White
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Viewer",
                        tint = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 420.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TerminalSurface)
                    .padding(12.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(
                        items = parsedLines,
                        key = { it.id },
                        contentType = { "log_line" }
                    ) { line ->
                        TerminalLogLineText(
                            text = line.text,
                            level = line.level
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ViewLogFilesScreenPreview() {
    APCodingLoggerTheme {
        ViewLogFilesScreen(
            state = MainUiState(
                logFiles = listOf(
                    LogFileInfo(
                        name = "APCodingLogger_01_Dec_2026.txt",
                        dateText = "Today • 8:30 PM",
                        sizeText = "248 KB",
                        format = LogFormat.TXT
                    ),
                    LogFileInfo(
                        name = "APCodingLogger_30_Nov_2026.txt",
                        dateText = "Yesterday • 9:15 PM",
                        sizeText = "512 KB",
                        format = LogFormat.TXT
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onSelectSortOrder = {},
            onViewFile = {},
            onShareFile = {},
            onDeleteFile = {},
            onShareAll = {},
            onExportZip = {},
            onClearAll = {},
            onDismissViewer = {},
            onCopyViewerContent = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LogFileViewerCardPreview() {
    APCodingLoggerTheme {
        LogFileViewerCard(
            viewerState = LogViewerState(
                fileName = "APCodingLogger_01_Dec_2026.txt",
                format = LogFormat.TXT,
                content = """
                    [21:30:10.100] [V/SampleApp] Verbose log triggered from sample app UI grid.
                    [21:30:11.200] [D/SampleApp] Debug log triggered: User clicked debug button.
                    [21:30:12.300] [I/SampleApp] Info log triggered: Application state steady.
                    [21:30:13.400] [W/SampleApp] Warn log triggered: Simulated high memory usage.
                    [21:30:14.500] [E/SampleApp] Error log triggered: Simulated network timeout exception.
                    [21:30:15.600] [WTF/SampleApp] WTF log triggered: What a Terrible Failure!
                """.trimIndent(),
                isTruncated = false
            ),
            onCopy = {},
            onDismiss = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
