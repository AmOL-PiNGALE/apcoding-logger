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

/**
 * Configuration options for sandbox file logging.
 */
data class LogFileConfig(
    val directoryName: String = "apcoding_logs",
    val fileNamePrefix: String = "APCodingLogger",
    val maxFileSizeBytes: Long = 5 * 1024 * 1024L, // 5 MB
    val maxFolderSizeBytes: Long = 20 * 1024 * 1024L, // 20 MB
    val format: LogFormat = LogFormat.TXT
)
