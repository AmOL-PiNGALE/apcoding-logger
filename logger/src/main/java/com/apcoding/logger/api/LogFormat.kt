/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

/**
 * Supported output formats for sandbox log files.
 */
enum class LogFormat(val fileExtension: String) {
    TXT("txt"),
    HTML("html")
}
