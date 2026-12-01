/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:26 pm
 *
 * Copyright (c) 2026 APCoding 
 * All rights reserved.
 */

package com.apcoding.logger.sample

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.apcoding.logger.api.APCodingLogger
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.api.LoggerConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogFileInfo(
    val name: String,
    val dateText: String,
    val sizeText: String,
    val format: LogFormat,
    val file: File? = null
)

data class ConsoleLogItem(
    val timestamp: String,
    val level: LogLevel,
    val tag: String,
    val message: String
)

data class MainUiState(
    val isInitialized: Boolean = true,
    val isFileLoggingEnabled: Boolean = true,
    val selectedLogFormat: LogFormat = LogFormat.TXT,
    val logFiles: List<LogFileInfo> = emptyList(),
    val consoleLogs: List<ConsoleLogItem> = emptyList()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    init {
        // Initialize APCodingLogger if not already initialized
        if (!APCodingLogger.isInitialized) {
            APCodingLogger.initialize(
                context = application,
                config = LoggerConfig(
                    isEnabled = true,
                    isFileLoggingEnabled = true
                )
            )
        }
        refreshLogFiles()
    }

    fun logVerbose() {
        val msg = "Verbose log triggered from sample app UI grid."
        APCodingLogger.v(msg)
        addConsoleLog(LogLevel.VERBOSE, "SampleApp", msg)
        refreshLogFiles()
    }

    fun logDebug() {
        val msg = "Debug log triggered: User clicked debug button."
        APCodingLogger.d(msg)
        addConsoleLog(LogLevel.DEBUG, "SampleApp", msg)
        refreshLogFiles()
    }

    fun logInfo() {
        val msg = "Info log triggered: Application state steady."
        APCodingLogger.i(msg)
        addConsoleLog(LogLevel.INFO, "SampleApp", msg)
        refreshLogFiles()
    }

    fun logWarn() {
        val msg = "Warn log triggered: Simulated high memory usage."
        APCodingLogger.w(msg)
        addConsoleLog(LogLevel.WARN, "SampleApp", msg)
        refreshLogFiles()
    }

    fun logError() {
        val msg = "Error log triggered: Simulated network timeout exception."
        APCodingLogger.e(msg, Throwable("Simulated Timeout Exception"))
        addConsoleLog(LogLevel.ERROR, "SampleApp", "$msg (Throwable: Simulated Timeout Exception)")
        refreshLogFiles()
    }

    fun logWtf() {
        val msg = "WTF log triggered: What a Terrible Failure!"
        APCodingLogger.wtf(msg)
        addConsoleLog(LogLevel.ASSERT, "SampleApp", msg)
        refreshLogFiles()
    }

    fun generateAllLogs() {
        logVerbose()
        logDebug()
        logInfo()
        logWarn()
        logError()
        logWtf()
    }

    fun clearConsoleLogs() {
        _uiState.update { it.copy(consoleLogs = emptyList()) }
    }

    fun toggleFileLogging(enabled: Boolean) {
        _uiState.update { it.copy(isFileLoggingEnabled = enabled) }
        APCodingLogger.updateConfig(
            LoggerConfig(
                isEnabled = true,
                isFileLoggingEnabled = enabled
            )
        )
    }

    fun setLogFormat(format: LogFormat) {
        _uiState.update { it.copy(selectedLogFormat = format) }
    }

    fun refreshLogFiles() {
        val context = getApplication<Application>()
        val logDir = File(context.filesDir, "apcoding_logs")
        val files = if (logDir.exists()) {
            logDir.listFiles()?.filter { it.isFile && (it.extension == "txt" || it.extension == "html") }
                ?.map { file ->
                    val lastModified = SimpleDateFormat("dd MMM • h:mm a", Locale.getDefault()).format(Date(file.lastModified()))
                    val sizeKb = "${(file.length() / 1024).coerceAtLeast(1)} KB"
                    val fmt = if (file.extension.equals("html", ignoreCase = true)) LogFormat.HTML else LogFormat.TXT
                    LogFileInfo(
                        name = file.name,
                        dateText = lastModified,
                        sizeText = sizeKb,
                        format = fmt,
                        file = file
                    )
                } ?: emptyList()
        } else {
            emptyList()
        }
        _uiState.update { it.copy(logFiles = files) }
    }

    fun deleteFile(fileInfo: LogFileInfo) {
        fileInfo.file?.let {
            if (it.exists()) {
                it.delete()
            }
        }
        refreshLogFiles()
    }

    fun clearAllLogs() {
        val context = getApplication<Application>()
        val logDir = File(context.filesDir, "apcoding_logs")
        if (logDir.exists()) {
            logDir.listFiles()?.forEach { it.delete() }
        }
        APCodingLogger.flush()
        refreshLogFiles()
    }

    private fun addConsoleLog(level: LogLevel, tag: String, message: String) {
        val time = dateFormat.format(Date())
        val item = ConsoleLogItem(time, level, tag, message)
        _uiState.update { state ->
            state.copy(consoleLogs = (state.consoleLogs + item).takeLast(100))
        }
    }
}
