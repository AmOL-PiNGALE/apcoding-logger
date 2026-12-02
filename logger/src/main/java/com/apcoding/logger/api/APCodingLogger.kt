/*
 * Created by AmOL-PiNGALE on 29/11/26, 9:03 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

import android.content.Context
import com.apcoding.logger.internal.LogFormatters
import com.apcoding.logger.internal.LoggerInitializer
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
