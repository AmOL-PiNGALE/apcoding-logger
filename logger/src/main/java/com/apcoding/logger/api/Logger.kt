/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

/**
 * Core logging contract interface for APCoding Logger.
 * Facilitates Dependency Injection (DI) and testing in consuming apps.
 */
interface Logger {
    fun v(tag: String, message: String)
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun w(tag: String, message: String)
    fun e(tag: String, throwable: Throwable? = null, message: String? = null)
    fun wtf(tag: String, message: String)

    fun v(message: String)
    fun d(message: String)
    fun i(message: String)
    fun w(message: String)
    fun e(throwable: Throwable? = null, message: String? = null)
    fun wtf(message: String)
}
