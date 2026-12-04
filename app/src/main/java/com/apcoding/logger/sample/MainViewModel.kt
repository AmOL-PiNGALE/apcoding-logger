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
import com.apcoding.logger.sample.model.ConsoleLogItem
import com.apcoding.logger.sample.model.LogFileInfo
import com.apcoding.logger.sample.model.LogSortOrder
import com.apcoding.logger.sample.ui.components.shortCode
import com.apcoding.logger.sample.ui.state.LogViewerState
import com.apcoding.logger.sample.ui.state.MainUiState
import com.apcoding.logger.sample.ui.state.SampleUiEvent
import java.io.File
import java.io.FileInputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class ReadLogPreviewResult(val content: String, val isTruncated: Boolean)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val nextLogId = AtomicLong(1L)
    private val consoleTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS", Locale.getDefault())
    private val fileTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    private val fileShortDateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())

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
        if (fileInfo.format == LogFormat.HTML) {
            if (!target.exists()) {
                _events.tryEmit(SampleUiEvent.ShowMessage("File is no longer available."))
                refreshLogFiles()
                return
            }
            _events.tryEmit(SampleUiEvent.OpenLogFile(target))
            return
        }
        viewModelScope.launch {
            val result = readLogPreview(target)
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
        _events.tryEmit(SampleUiEvent.ShareLogFile(target))
    }

    fun shareAllFiles() {
        if (_uiState.value.logFiles.isEmpty()) {
            _events.tryEmit(SampleUiEvent.ShowMessage("No log files to share."))
            return
        }
        _events.tryEmit(SampleUiEvent.ShareAllLogFiles)
    }

    fun exportZip() {
        if (_uiState.value.logFiles.isEmpty()) {
            _events.tryEmit(SampleUiEvent.ShowMessage("No log files to export."))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val zipFile = withContext(Dispatchers.IO) {
                APCodingLogger.exportLogsAsZip(
                    context = getApplication(),
                    launchShareSheet = false
                )
            }
            _uiState.update { it.copy(isExporting = false) }
            if (zipFile != null) {
                _events.tryEmit(SampleUiEvent.ShareLogFile(zipFile))
            } else {
                _events.tryEmit(SampleUiEvent.ShowMessage("Failed to export log archive."))
            }
        }
    }

    fun deleteFile(fileInfo: LogFileInfo) {
        val target = fileInfo.file ?: return
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) {
                APCodingLogger.deleteLogFile(target)
            }
            loadAndPublishLogFiles()
            if (deleted) {
                _events.tryEmit(SampleUiEvent.ShowMessage("Deleted ${fileInfo.name}"))
            }
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            val existingCount = _uiState.value.logFiles.size
            val cleared = withContext(Dispatchers.IO) {
                APCodingLogger.clearAllLogFiles(getApplication())
            }
            loadAndPublishLogFiles()
            _events.tryEmit(
                SampleUiEvent.ShowMessage(
                    when {
                        existingCount == 0 -> "No log files to clear."
                        cleared -> "Cleared $existingCount log ${if (existingCount == 1) "file" else "files"}."
                        else -> "Failed to clear some log files."
                    }
                )
            )
        }
    }

    private suspend fun loadAndPublishLogFiles() {
        val sortOrder = _uiState.value.sortOrder
        val files = withContext(Dispatchers.IO) {
            val rawFiles = APCodingLogger.getLogFiles(getApplication())
            val today = LocalDate.now()
            val yesterday = today.minusDays(1)
            val zoneId = ZoneId.systemDefault()

            val mapped = rawFiles.map { file ->
                val modifiedMillis = file.lastModified()
                val modifiedDateTime = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(modifiedMillis),
                    zoneId
                )
                val datePrefix = when (modifiedDateTime.toLocalDate()) {
                    today -> "Today"
                    yesterday -> "Yesterday"
                    else -> modifiedDateTime.format(fileShortDateFormatter)
                }
                val formattedTime = modifiedDateTime.format(fileTimeFormatter)
                val format = if (file.extension.equals("html", ignoreCase = true)) {
                    LogFormat.HTML
                } else {
                    LogFormat.TXT
                }
                LogFileInfo(
                    name = file.name,
                    dateText = "$datePrefix • $formattedTime",
                    sizeText = formatFileSize(file.length()),
                    format = format,
                    lastModifiedMillis = modifiedMillis,
                    file = file
                )
            }

            when (sortOrder) {
                LogSortOrder.NEWEST_FIRST -> mapped
                LogSortOrder.NAME_ASC -> mapped.sortedBy { it.name.lowercase(Locale.getDefault()) }
            }
        }
        _uiState.update { it.copy(logFiles = files) }
    }

    private suspend fun readLogPreview(file: File): ReadLogPreviewResult = withContext(Dispatchers.IO) {
        APCodingLogger.flush()
        if (!file.exists() || !file.isFile) {
            return@withContext ReadLogPreviewResult(content = "", isTruncated = false)
        }
        val length = file.length()
        if (length <= MAX_PREVIEW_BYTES) {
            ReadLogPreviewResult(content = file.readText(), isTruncated = false)
        } else {
            val buffer = ByteArray(MAX_PREVIEW_BYTES.toInt())
            FileInputStream(file).use { input ->
                var remainingToSkip = length - MAX_PREVIEW_BYTES
                while (remainingToSkip > 0) {
                    val skipped = input.skip(remainingToSkip)
                    if (skipped <= 0) break
                    remainingToSkip -= skipped
                }
                val bytesRead = input.read(buffer)
                val text = if (bytesRead > 0) String(buffer, 0, bytesRead) else ""
                ReadLogPreviewResult(content = text, isTruncated = true)
            }
        }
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
                val errorDetail = exception.message ?: exception.javaClass.simpleName
                consoleMessage = "$msg (Throwable: $errorDetail)"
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

    private fun buildLoggerConfig(state: MainUiState): LoggerConfig = LoggerConfig(
        isEnabled = state.isLoggerEnabled,
        consoleMinLogLevel = LogLevel.VERBOSE,
        isFileLoggingEnabled = state.isFileLoggingEnabled,
        fileMinLogLevel = LogLevel.VERBOSE,
        fileConfig = LogFileConfig(format = state.selectedLogFormat)
    )

    private fun formatFileSize(bytes: Long): String = when {
        bytes < BYTES_PER_KB -> "$bytes B"

        bytes < BYTES_PER_MB -> {
            val kb = bytes.toDouble() / BYTES_PER_KB
            if (kb < SINGLE_DIGIT_KB_THRESHOLD) {
                String.format(Locale.getDefault(), "%.1f KB", kb)
            } else {
                "${bytes / BYTES_PER_KB} KB"
            }
        }

        else -> String.format(Locale.getDefault(), "%.2f MB", bytes.toDouble() / BYTES_PER_MB)
    }

    private companion object {
        const val SAMPLE_TAG = "SampleApp"
        const val MAX_CONSOLE_LOGS = 100
        const val MAX_PREVIEW_BYTES = 256 * 1024L
        const val BYTES_PER_KB = 1024L
        const val BYTES_PER_MB = BYTES_PER_KB * BYTES_PER_KB
        const val SINGLE_DIGIT_KB_THRESHOLD = 10.0
    }
}
