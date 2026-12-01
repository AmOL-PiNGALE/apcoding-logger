/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:26 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apcoding.logger.api.APCodingLogger
import com.apcoding.logger.api.LogFileConfig
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.api.LoggerConfig
import com.apcoding.logger.sample.data.LogFileManager
import com.apcoding.logger.sample.ui.components.shortCode
import com.apcoding.logger.sample.model.ConsoleLogItem
import com.apcoding.logger.sample.model.LogFileInfo
import com.apcoding.logger.sample.model.LogSortOrder
import com.apcoding.logger.sample.ui.state.LogViewerState
import com.apcoding.logger.sample.ui.state.MainUiState
import com.apcoding.logger.sample.ui.state.SampleUiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val logFileManager = LogFileManager(application)
    private val nextLogId = AtomicLong(1L)
    private val consoleTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS", Locale.getDefault())

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SampleUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<SampleUiEvent> = _events.asSharedFlow()

    init {
        if (!APCodingLogger.isInitialized) {
            APCodingLogger.initialize(
                context = application,
                config = buildLoggerConfig(_uiState.value)
            )
        }
        _uiState.update { it.copy(isInitialized = APCodingLogger.isInitialized) }
        refreshLogFiles()
    }

    fun logSample(level: LogLevel) {
        val currentState = _uiState.value
        if (!currentState.isInitialized || !currentState.isLoggerEnabled) {
            _events.tryEmit(SampleUiEvent.ShowMessage("Logger is paused. Resume it from the menu to log."))
            return
        }

        val item = dispatchSampleLog(level)
        appendConsoleItems(listOf(item))

        if (currentState.isFileLoggingEnabled) {
            viewModelScope.launch {
                logFileManager.appendLog(item, currentState.selectedLogFormat)
                loadAndPublishLogFiles()
            }
        }
    }

    fun generateAllLogs() {
        val currentState = _uiState.value
        if (!currentState.isInitialized || !currentState.isLoggerEnabled) {
            _events.tryEmit(SampleUiEvent.ShowMessage("Logger is paused. Resume it from the menu to log."))
            return
        }

        val items = LogLevel.entries.map { level -> dispatchSampleLog(level) }
        appendConsoleItems(items)

        if (currentState.isFileLoggingEnabled) {
            viewModelScope.launch {
                items.forEach { item ->
                    logFileManager.appendLog(item, currentState.selectedLogFormat)
                }
                loadAndPublishLogFiles()
            }
        }
    }

    fun clearConsoleLogs() {
        _uiState.update { it.copy(consoleLogs = emptyList()) }
    }

    fun copyConsoleLogs() {
        val logs = _uiState.value.consoleLogs
        if (logs.isEmpty()) {
            _events.tryEmit(SampleUiEvent.ShowMessage("Console is empty."))
            return
        }
        val formatted = logs.joinToString(separator = "\n") { item ->
            "[${item.timestamp}] [${item.level.shortCode()}/${item.tag}] ${item.message}"
        }
        _events.tryEmit(SampleUiEvent.CopyToClipboard("APCodingLogger Console", formatted))
        _events.tryEmit(SampleUiEvent.ShowMessage("Copied ${logs.size} console logs."))
    }

    fun toggleLoggerEnabled(enabled: Boolean) {
        _uiState.update { state ->
            val updated = state.copy(isLoggerEnabled = enabled)
            APCodingLogger.updateConfig(buildLoggerConfig(updated))
            updated
        }
        _events.tryEmit(
            SampleUiEvent.ShowMessage(if (enabled) "Logger resumed." else "Logger paused.")
        )
    }

    fun toggleFileLogging(enabled: Boolean) {
        _uiState.update { state ->
            val updated = state.copy(isFileLoggingEnabled = enabled)
            APCodingLogger.updateConfig(buildLoggerConfig(updated))
            updated
        }
    }

    fun setLogFormat(format: LogFormat) {
        _uiState.update { state ->
            val updated = state.copy(selectedLogFormat = format)
            APCodingLogger.updateConfig(buildLoggerConfig(updated))
            updated
        }
    }

    fun setSortOrder(sortOrder: LogSortOrder) {
        _uiState.update { it.copy(sortOrder = sortOrder) }
        refreshLogFiles()
    }

    fun refreshLogFiles() {
        viewModelScope.launch {
            loadAndPublishLogFiles()
        }
    }

    fun viewFile(fileInfo: LogFileInfo) {
        val target = fileInfo.file ?: return
        viewModelScope.launch {
            val result = logFileManager.readLogFile(target)
            _uiState.update {
                it.copy(
                    viewerState = LogViewerState(
                        fileName = fileInfo.name,
                        format = fileInfo.format,
                        content = result.content.ifBlank { "(File is empty)" },
                        isTruncated = result.isTruncated
                    )
                )
            }
        }
    }

    fun dismissViewer() {
        _uiState.update { it.copy(viewerState = null) }
    }

    fun copyViewerContent() {
        val viewer = _uiState.value.viewerState ?: return
        _events.tryEmit(SampleUiEvent.CopyToClipboard(viewer.fileName, viewer.content))
        _events.tryEmit(SampleUiEvent.ShowMessage("Copied ${viewer.fileName} content."))
    }

    fun shareFile(fileInfo: LogFileInfo) {
        val target = fileInfo.file
        if (target == null || !target.exists()) {
            _events.tryEmit(SampleUiEvent.ShowMessage("File is no longer available."))
            refreshLogFiles()
            return
        }
        val uri = logFileManager.getShareUri(target)
        val mimeType = if (fileInfo.format == LogFormat.HTML) "text/html" else "text/plain"
        _events.tryEmit(
            SampleUiEvent.ShareFiles(
                uris = listOf(uri),
                mimeType = mimeType,
                chooserTitle = "Share ${fileInfo.name}"
            )
        )
    }

    fun shareAllFiles() {
        val files = _uiState.value.logFiles.mapNotNull { it.file }.filter { it.exists() }
        if (files.isEmpty()) {
            _events.tryEmit(SampleUiEvent.ShowMessage("No log files to share."))
            return
        }
        val uris = files.map { logFileManager.getShareUri(it) }
        _events.tryEmit(
            SampleUiEvent.ShareFiles(
                uris = uris,
                mimeType = "*/*",
                chooserTitle = "Share All Log Files"
            )
        )
    }

    fun exportZip() {
        val files = _uiState.value.logFiles
        if (files.isEmpty()) {
            _events.tryEmit(SampleUiEvent.ShowMessage("No log files to export."))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val zipFile = logFileManager.exportZip(files)
            _uiState.update { it.copy(isExporting = false) }
            if (zipFile != null) {
                val uri = logFileManager.getShareUri(zipFile)
                _events.tryEmit(
                    SampleUiEvent.ShareFiles(
                        uris = listOf(uri),
                        mimeType = "application/zip",
                        chooserTitle = "Export Logs ZIP"
                    )
                )
            } else {
                _events.tryEmit(SampleUiEvent.ShowMessage("Failed to export log archive."))
            }
        }
    }

    fun deleteFile(fileInfo: LogFileInfo) {
        val target = fileInfo.file ?: return
        viewModelScope.launch {
            val deleted = logFileManager.deleteLogFile(target)
            loadAndPublishLogFiles()
            if (deleted) {
                _events.tryEmit(SampleUiEvent.ShowMessage("Deleted ${fileInfo.name}"))
            }
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            val count = logFileManager.clearAllLogs()
            APCodingLogger.flush()
            loadAndPublishLogFiles()
            _events.tryEmit(
                SampleUiEvent.ShowMessage(
                    if (count > 0) "Cleared $count log ${if (count == 1) "file" else "files"}."
                    else "No log files to clear."
                )
            )
        }
    }

    private suspend fun loadAndPublishLogFiles() {
        val files = logFileManager.loadLogFiles(_uiState.value.sortOrder)
        _uiState.update { it.copy(logFiles = files) }
    }

    private fun dispatchSampleLog(level: LogLevel): ConsoleLogItem {
        val tag = SAMPLE_TAG
        val consoleMessage: String
        when (level) {
            LogLevel.VERBOSE -> {
                val msg = "Verbose log triggered from sample app UI grid."
                APCodingLogger.v(tag, msg)
                consoleMessage = msg
            }
            LogLevel.DEBUG -> {
                val msg = "Debug log triggered: User clicked debug button."
                APCodingLogger.d(tag, msg)
                consoleMessage = msg
            }
            LogLevel.INFO -> {
                val msg = "Info log triggered: Application state steady."
                APCodingLogger.i(tag, msg)
                consoleMessage = msg
            }
            LogLevel.WARN -> {
                val msg = "Warn log triggered: Simulated high memory usage."
                APCodingLogger.w(tag, msg)
                consoleMessage = msg
            }
            LogLevel.ERROR -> {
                val msg = "Error log triggered: Simulated network timeout exception."
                val exception = Throwable("Simulated Timeout Exception")
                APCodingLogger.e(tag, exception, msg)
                consoleMessage = "$msg (Throwable: ${exception.message})"
            }
            LogLevel.ASSERT -> {
                val msg = "WTF log triggered: What a Terrible Failure!"
                APCodingLogger.wtf(tag, msg)
                consoleMessage = msg
            }
        }

        return ConsoleLogItem(
            id = nextLogId.getAndIncrement(),
            timestamp = LocalTime.now().format(consoleTimeFormatter),
            level = level,
            tag = tag,
            message = consoleMessage
        )
    }

    private fun appendConsoleItems(newItems: List<ConsoleLogItem>) {
        _uiState.update { state ->
            state.copy(consoleLogs = (state.consoleLogs + newItems).takeLast(MAX_CONSOLE_LOGS))
        }
    }

    private fun buildLoggerConfig(state: MainUiState): LoggerConfig {
        return LoggerConfig(
            isEnabled = state.isLoggerEnabled,
            consoleMinLogLevel = LogLevel.VERBOSE,
            isFileLoggingEnabled = state.isFileLoggingEnabled,
            fileMinLogLevel = LogLevel.VERBOSE,
            fileConfig = LogFileConfig(format = state.selectedLogFormat)
        )
    }

    private companion object {
        const val SAMPLE_TAG = "SampleApp"
        const val MAX_CONSOLE_LOGS = 100
    }
}
