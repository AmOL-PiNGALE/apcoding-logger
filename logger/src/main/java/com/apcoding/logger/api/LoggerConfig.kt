/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

import com.apcoding.logger.security.LogRedactor

/**
 * Master configuration object for APCoding Logger.
 */
data class LoggerConfig(
    val isEnabled: Boolean = true,
    val consoleMinLogLevel: LogLevel = LogLevel.DEBUG,
    val isFileLoggingEnabled: Boolean = false,
    val fileMinLogLevel: LogLevel = LogLevel.DEBUG,
    val fileConfig: LogFileConfig = LogFileConfig(),
    val redactor: LogRedactor? = null
)

/**
 * Configuration options for sandbox file logging.
 */
data class LogFileConfig(
    val directoryName: String = "apcoding_logs",
    val maxFileSizeBytes: Long = 5 * 1024 * 1024L, // 5 MB
    val format: LogFormat = LogFormat.TXT
)
