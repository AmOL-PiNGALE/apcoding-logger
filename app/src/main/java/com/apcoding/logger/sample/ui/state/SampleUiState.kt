/*
 * Created by AmOL-PiNGALE on 01/12/26, 9:58 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample.ui.state

import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.sample.model.ConsoleLogItem
import com.apcoding.logger.sample.model.LogFileInfo
import com.apcoding.logger.sample.model.LogSortOrder
import java.io.File

data class LogViewerState(val fileName: String, val format: LogFormat, val content: String, val isTruncated: Boolean)

data class MainUiState(
    val isInitialized: Boolean = true,
    val isLoggerEnabled: Boolean = true,
    val isFileLoggingEnabled: Boolean = true,
    val selectedLogFormat: LogFormat = LogFormat.TXT,
    val sortOrder: LogSortOrder = LogSortOrder.NEWEST_FIRST,
    val logFiles: List<LogFileInfo> = emptyList(),
    val consoleLogs: List<ConsoleLogItem> = emptyList(),
    val viewerState: LogViewerState? = null,
    val isExporting: Boolean = false
)

sealed interface SampleUiEvent {
    data class ShowMessage(val message: String) : SampleUiEvent
    data class OpenLogFile(val file: File) : SampleUiEvent
    data class ShareLogFile(val file: File) : SampleUiEvent
    data object ShareAllLogFiles : SampleUiEvent
    data class CopyToClipboard(val label: String, val text: String) : SampleUiEvent
}
