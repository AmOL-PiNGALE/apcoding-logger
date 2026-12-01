/*
 * Created by AmOL-PiNGALE on 01/12/26, 10:56 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample.model

import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.api.LogLevel
import java.io.File

enum class LogSortOrder {
    NEWEST_FIRST,
    NAME_ASC
}

data class LogFileInfo(
    val name: String,
    val dateText: String,
    val sizeText: String,
    val format: LogFormat,
    val lastModifiedMillis: Long = 0L,
    val file: File? = null
)

data class ConsoleLogItem(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val tag: String,
    val message: String
)
