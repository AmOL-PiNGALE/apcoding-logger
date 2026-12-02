/*
 * Created by AmOL-PiNGALE on 29/11/26, 9:04 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

/**
 * Contract for log output destinations.
 */
interface LoggerTree {
    fun isLoggable(tag: String?, priority: Int): Boolean
    fun log(priority: Int, tag: String?, message: String, throwable: Throwable?)
    fun flush() {}
    fun shutdown() {}
}
