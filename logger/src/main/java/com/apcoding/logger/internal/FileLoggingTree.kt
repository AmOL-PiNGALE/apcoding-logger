/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:46 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import com.apcoding.logger.api.LoggerConfig
import com.apcoding.logger.api.LoggerTree
import java.io.File
import java.time.LocalDate
import timber.log.Timber

internal class FileLoggingTree(
    val logDir: File,
    @Volatile var config: LoggerConfig,
    dateProvider: () -> LocalDate = { LocalDate.now() }
) : Timber.Tree(),
    LoggerTree {

    private val writer = LogFileWriter(
        logDir = logDir,
        initialConfig = config.fileConfig,
        dateProvider = dateProvider
    )

    fun updateConfig(newConfig: LoggerConfig) {
        config = newConfig
        writer.updateConfig(newConfig.fileConfig)
    }

    override fun isLoggable(tag: String?, priority: Int): Boolean {
        val currentConfig = config
        if (!currentConfig.isEnabled || !currentConfig.isFileLoggingEnabled) return false
        return priority >= currentConfig.fileMinLogLevel.priority
    }

    override fun log(priority: Int, tag: String?, message: String, throwable: Throwable?) {
        val currentRedactor = config.redactor
        val safeMessage = currentRedactor?.redact(message) ?: message
        val formattedLine = LogFormatters.formatLine(
            priority = priority,
            tag = tag,
            message = safeMessage,
            throwable = throwable,
            redactor = currentRedactor
        )
        writer.write(formattedLine)
    }

    override fun flush() {
        writer.flush()
    }

    fun resetWriterIfMatches(target: File? = null) {
        writer.resetWriterIfMatches(target)
    }

    override fun shutdown() {
        writer.shutdown()
    }
}
