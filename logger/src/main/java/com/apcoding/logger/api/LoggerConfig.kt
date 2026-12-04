/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

import com.apcoding.logger.security.DefaultLogRedactor
import com.apcoding.logger.security.LogRedactor

/**
 * Master configuration object for APCoding Logger.
 *
 * @property redactor Redactor applied to log output. Defaults to [DefaultLogRedactor].
 * Pass `null` to disable redaction.
 */
data class LoggerConfig(
    val isEnabled: Boolean = true,
    val consoleMinLogLevel: LogLevel = LogLevel.DEBUG,
    val isFileLoggingEnabled: Boolean = false,
    val fileMinLogLevel: LogLevel = LogLevel.DEBUG,
    val fileConfig: LogFileConfig = LogFileConfig(),
    val redactor: LogRedactor? = DefaultLogRedactor()
)

private const val DEFAULT_MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L // 5 MB
private const val DEFAULT_MAX_FOLDER_SIZE_BYTES = 20L * 1024L * 1024L // 20 MB

/**
 * Configuration options for sandbox file logging.
 */
data class LogFileConfig(
    val directoryName: String = "apcoding_logs",
    val fileNamePrefix: String = "APCodingLogger",
    val maxFileSizeBytes: Long = DEFAULT_MAX_FILE_SIZE_BYTES,
    val maxFolderSizeBytes: Long = DEFAULT_MAX_FOLDER_SIZE_BYTES,
    val format: LogFormat = LogFormat.TXT
)
