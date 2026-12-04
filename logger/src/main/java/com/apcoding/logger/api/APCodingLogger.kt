/*
 * Created by AmOL-PiNGALE on 29/11/26, 9:03 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

import android.content.Context
import com.apcoding.logger.internal.LogFileManager
import com.apcoding.logger.internal.LogFormatters
import com.apcoding.logger.internal.LogSharing
import com.apcoding.logger.internal.LoggerInitializer
import java.io.File
import timber.log.Timber

/**
 * APCoding Logger primary entry point singleton implementing [Logger] interface.
 */
object APCodingLogger : Logger {

    @Volatile
    private var _isInitialized: Boolean = false

    @Volatile
    private var currentConfig: LoggerConfig = LoggerConfig()

    @Volatile
    private var appContext: Context? = null

    /**
     * Returns true if APCodingLogger has been initialized.
     */
    val isInitialized: Boolean
        get() = _isInitialized

    /**
     * Initializes the APCoding Logger with context and optional configuration.
     */
    @Synchronized
    fun initialize(context: Context, config: LoggerConfig = LoggerConfig()) {
        appContext = context.applicationContext
        currentConfig = config
        LoggerInitializer.initialize(context, config)
        _isInitialized = true
    }

    /**
     * Dynamically updates the active configuration.
     */
    @Synchronized
    fun updateConfig(config: LoggerConfig) {
        currentConfig = config
        LoggerInitializer.updateConfig(appContext, config)
    }

    /**
     * Safely flushes all pending log operations.
     */
    fun flush() {
        LoggerInitializer.flush()
    }

    /**
     * Shuts down APCodingLogger resources without removing non-APCoding Timber trees.
     */
    @Synchronized
    fun shutdown() {
        LoggerInitializer.shutdown()
        _isInitialized = false
        appContext = null
    }

    // --- File Management & Sharing Convenience Methods ---

    /**
     * Returns all stored `.txt` and `.html` log files sorted newest-first.
     * Flushes any pending log writes before scanning.
     */
    fun getLogFiles(context: Context): List<File> {
        LoggerInitializer.flush()
        return LogFileManager.getLogFiles(context, currentConfig.fileConfig.directoryName)
    }

    /**
     * Returns the total disk space in bytes occupied by stored log files.
     */
    fun getLogDirectorySize(context: Context): Long {
        LoggerInitializer.flush()
        return LogFileManager.getLogDirectorySize(context, currentConfig.fileConfig.directoryName)
    }

    /**
     * Deletes a specific log file, safely closing the active writer if it targets this file.
     */
    fun deleteLogFile(file: File): Boolean {
        LoggerInitializer.resetFileWriter(file)
        return LogFileManager.deleteLogFile(file)
    }

    /**
     * Deletes all stored log files in the configured log directory.
     */
    fun clearAllLogFiles(context: Context): Boolean {
        LoggerInitializer.resetFileWriter(null)
        return LogFileManager.clearAllLogFiles(context, currentConfig.fileConfig.directoryName)
    }

    /**
     * Shares a single log or exported ZIP file via Android's System Share Sheet using FileProvider.
     */
    fun shareLogFile(context: Context, file: File): Boolean =
        LogSharing.shareLogFile(context, file, currentConfig.fileConfig.directoryName)

    /**
     * Opens a stored log file (such as an HTML report) in an external viewer/browser app using FileProvider.
     */
    fun openLogFile(context: Context, file: File): Boolean {
        LoggerInitializer.flush()
        return LogSharing.openLogFile(context, file, currentConfig.fileConfig.directoryName)
    }

    /**
     * Shares all stored log files via Android's System Share Sheet using FileProvider.
     */
    fun shareAllLogFiles(context: Context): Boolean {
        LoggerInitializer.flush()
        return LogSharing.shareAllLogFiles(context, currentConfig.fileConfig.directoryName)
    }

    /**
     * Compresses all stored log files into `APCodingLogger_Export_<TIMESTAMP>.zip` in cache storage
     * and optionally launches the Android System Share Sheet.
     */
    fun exportLogsAsZip(context: Context, launchShareSheet: Boolean = true): File? {
        LoggerInitializer.flush()
        val zipFile = LogFileManager.exportLogsAsZip(context, currentConfig.fileConfig.directoryName)
            ?: return null
        if (launchShareSheet) {
            LogSharing.shareLogFile(
                context = context,
                file = zipFile,
                directoryName = currentConfig.fileConfig.directoryName,
                chooserTitle = "Export Logs ZIP"
            )
        }
        return zipFile
    }

    // --- Tagged Logging Methods ---

    override fun v(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).v(message)
    }

    override fun d(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).d(message)
    }

    override fun i(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).i(message)
    }

    override fun w(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).w(message)
    }

    override fun e(tag: String, throwable: Throwable?, message: String?) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        val combined = formatErrorPayload(throwable, message) ?: return
        Timber.tag(tag).e(combined)
    }

    override fun wtf(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).wtf(message)
    }

    // --- Untagged Logging Methods ---

    override fun v(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.v(message)
    }

    override fun d(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.d(message)
    }

    override fun i(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.i(message)
    }

    override fun w(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.w(message)
    }

    override fun e(throwable: Throwable?, message: String?) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        val combined = formatErrorPayload(throwable, message) ?: return
        Timber.e(combined)
    }

    override fun wtf(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.wtf(message)
    }

    private fun formatErrorPayload(throwable: Throwable?, message: String?): String? {
        if (throwable == null) return message
        val shortTrace = LogFormatters.formatShortThrowable(throwable)
        return if (message.isNullOrEmpty()) shortTrace else "$message\n$shortTrace"
    }
}
